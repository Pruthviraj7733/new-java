package com.pruthvi.orders;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="customer_orders")
public class OrderEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String customerName;
 @Column(nullable=false,length=120) private String product;
 @Column(nullable=false) private Integer quantity;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private OrderStatus status=OrderStatus.CREATED;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected OrderEntity() {}
 public OrderEntity(String customerName,String product,Integer quantity) {
  this.customerName=customerName;this.product=product;this.quantity=quantity;
 }
 public Long getId(){return id;}
 public String getCustomerName(){return customerName;}
 public String getProduct(){return product;}
 public Integer getQuantity(){return quantity;}
 public OrderStatus getStatus(){return status;}
 public Instant getCreatedAt(){return createdAt;}
 public void setStatus(OrderStatus status){this.status=status;}
}