package com.sunwai.complaint;

public record ComplaintReceiptResponse(
    String referenceNo,
    String statusCode,  // shown ONCE — never stored in plaintext
    String chamberPin,  // shown ONCE — never stored in plaintext
    String status
) {}
