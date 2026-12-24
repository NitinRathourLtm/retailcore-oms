package com.retailcore.oms.response;

public record CustomerResponse(Long customerId,String firstName,String lastName,String email,String phoneNumber,String address,boolean status) {}
