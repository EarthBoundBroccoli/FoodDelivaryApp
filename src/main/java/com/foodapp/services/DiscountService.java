package com.foodapp.services;

public class DiscountService {

    public double applyCoupon(String code, double currentTotal) {
        // Simple logic: If code is "WELCOME10", give 10% off
        if ("WELCOME10".equals(code)) {
            System.out.println("Coupon applied! 10% discount subtracted.");
            return currentTotal * 0.90;
        } else if ("SAVE5".equals(code)) {
            System.out.println("Coupon applied! $5 discount subtracted.");
            return Math.max(0, currentTotal - 5.0);
        } else {
            System.out.println("Invalid coupon code.");
            return currentTotal;
        }
    }
}