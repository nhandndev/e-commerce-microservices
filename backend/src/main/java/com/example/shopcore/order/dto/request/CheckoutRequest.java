package com.example.shopcore.order.dto.request;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.order.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.UniqueElements;

@Getter
@Setter
public class CheckoutRequest {
    @NotEmpty
    @UniqueElements
    private List<@NotNull UUID> cartItemIds;

    @NotNull
    @PositiveOrZero
    private Long cartVersion;

    @NotBlank
    @Size(max = 100)
    private String recipientName;

    @NotBlank
    @Size(max = 20)
    private String phone;

    @NotBlank
    @Size(max = 300)
    private String addressLine;

    @NotNull
    private PaymentMethod paymentMethod;
}
