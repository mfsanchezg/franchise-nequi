package co.com.nequi.franchises.r2dbc.product;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("products")
public record ProductData(@Id String id, String branchId, String name, Integer stock) {
}