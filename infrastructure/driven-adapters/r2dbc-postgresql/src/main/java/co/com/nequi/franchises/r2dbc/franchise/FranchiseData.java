package co.com.nequi.franchises.r2dbc.franchise;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("franchises")
public record FranchiseData(@Id String id, String name) {
}