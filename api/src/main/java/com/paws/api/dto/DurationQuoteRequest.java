package com.paws.api.dto;

public class DurationQuoteRequest {
    public String size;                 // XS,S,M,L,XL
    public String coatType;             // short,long,curly,doodle
    public Integer daysSinceLastGroom;  // can be null
    public boolean repeatCustomer;
    public int numberOfDogs = 1;
}
