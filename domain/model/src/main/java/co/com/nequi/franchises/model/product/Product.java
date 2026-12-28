package co.com.nequi.franchises.model.product;

import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class Product {
    String id;
    String branchId;
    String name;
    Integer stock;
}