package com.pruthvi.orders;
import jakarta.validation.constraints.*;
public record CreateOrderRequest(
 @NotBlank @Size(max=120) String customerName,
 @NotBlank @Size(max=120) String product,
 @NotNull @Min(1) @Max(10000) Integer quantity
) {}