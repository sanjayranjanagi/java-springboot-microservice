package com.order_service.order_service.service;

import com.order_service.order_service.dto.InventoryResponse;
import com.order_service.order_service.dto.OrderLineItemDto;
import com.order_service.order_service.dto.OrderRequest;
import com.order_service.order_service.model.Order;
import com.order_service.order_service.model.OrderLineItems;
import com.order_service.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    private final WebClient.Builder webClientBuilder;

    public String placeOrder(OrderRequest orderRequest){
        Order order=new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        List<OrderLineItems> orderLineItems=orderRequest.getOrderLineItemDtoList()
                .stream()
                .map(this::mapToDto)
                .toList();

        order.setOrderLineItemList(orderLineItems);

        List<String>skuCodes=order.getOrderLineItemList().stream()
                .map(OrderLineItems::getSkuCode)
                .toList();
        //call Inventory Service and Place the Order if Product is in Stock
        //This is making Synchronous call to Inventory
        InventoryResponse[] inventoryResponseArray = webClientBuilder.build().get().uri("http://Inventory-service/api/inventory",
                        uriBuilder -> uriBuilder.queryParam("skuCode",skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .block();

        boolean allProductsInStock=Arrays.stream(inventoryResponseArray).allMatch(InventoryResponse::getIsInStock);
        if(allProductsInStock) {
            orderRepository.save(order);
            return "Order Placed Successfully";
        }else{
            throw new IllegalArgumentException("Product is not in stock, please try again ");
        }
    }

    public OrderLineItems mapToDto(OrderLineItemDto orderLineItemDto){
        OrderLineItems orderLineItem=new OrderLineItems();
        orderLineItem.setQuantity(orderLineItemDto.getQuantity());
        orderLineItem.setPrice(orderLineItemDto.getPrice());
        orderLineItem.setSkuCode(orderLineItemDto.getSkuCode());
        return orderLineItem;
    }
}
