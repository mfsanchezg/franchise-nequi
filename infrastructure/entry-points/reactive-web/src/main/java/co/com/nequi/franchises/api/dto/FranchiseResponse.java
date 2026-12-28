package co.com.nequi.franchises.api.dto;

import co.com.nequi.franchises.model.franchise.Franchise;

public record FranchiseResponse(String id, String name) {
    public static FranchiseResponse from(Franchise franchise) {
        return new FranchiseResponse(franchise.getId(), franchise.getName());
    }
}