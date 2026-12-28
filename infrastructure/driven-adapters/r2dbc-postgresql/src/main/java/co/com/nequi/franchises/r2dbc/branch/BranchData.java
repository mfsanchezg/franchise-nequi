package co.com.nequi.franchises.r2dbc.branch;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("branches")
public record BranchData(@Id String id, String franchiseId, String name) {
}