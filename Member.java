package com.example.splitbill.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
public class Member {
    @Id
    private String id;
    private String name;
    private double amountPaid;

    public Member() {
        this.id = UUID.randomUUID().toString();
    }

    public Member(String name, double amountPaid) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.amountPaid = amountPaid;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getAmountPaid() { return amountPaid; }

    public void setName(String name) { this.name = name; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }
}
