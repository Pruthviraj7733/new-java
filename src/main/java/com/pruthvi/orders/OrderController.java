package com.pruthvi.orders;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final OrderRepository repository;
 public OrderController(OrderRepository repository){this.repository=repository;}
 @GetMapping public List<OrderEntity> list(){return repository.findAll();}
 @GetMapping("/{id}") public OrderEntity get(@PathVariable Long id){return find(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public OrderEntity create(@Valid @RequestBody CreateOrderRequest request){
  return repository.save(new OrderEntity(request.customerName(),request.product(),request.quantity()));
 }
 @PatchMapping("/{id}/status")
 public OrderEntity updateStatus(@PathVariable Long id,@RequestParam OrderStatus status){
  OrderEntity order=find(id);order.setStatus(status);return repository.save(order);
 }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void delete(@PathVariable Long id){
  if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found");
  repository.deleteById(id);
 }
 private OrderEntity find(Long id){
  return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
 }
}