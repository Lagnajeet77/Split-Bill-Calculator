package com.example.splitbill.service;

import com.example.splitbill.model.Member;
import com.example.splitbill.model.Transaction;
import com.example.splitbill.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SplitService {
    private final MemberRepository memberRepository;

    public SplitService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member addMember(Member m) {
        return memberRepository.save(m);
    }

    public List<Member> getAll() {
        return memberRepository.findAll();
    }

    public void clearAll() {
        memberRepository.deleteAll();
    }

    public Map<String, Double> computeBalance() {
        List<Member> members = memberRepository.findAll();
        double total = members.stream().mapToDouble(Member::getAmountPaid).sum();
        int n = members.size();
        Map<String, Double> balance = new HashMap<>();
        if (n == 0) return balance;
        double share = total / n;
        for (Member m : members) {
            balance.put(m.getName(), Math.round((m.getAmountPaid() - share) * 100.0) / 100.0);
        }
        return balance;
    }

    public List<Transaction> settle() {
        Map<String, Double> balance = computeBalance();
        List<Transaction> txns = new ArrayList<>();
        // separate creditors and debtors
        PriorityQueue<Map.Entry<String, Double>> creditors = new PriorityQueue<>((a,b)-> Double.compare(b.getValue(), a.getValue()));
        PriorityQueue<Map.Entry<String, Double>> debtors = new PriorityQueue<>((a,b)-> Double.compare(a.getValue(), b.getValue()));
        for (Map.Entry<String, Double> e : balance.entrySet()) {
            if (e.getValue() > 0.009) creditors.add(e);
            else if (e.getValue() < -0.009) debtors.add(e);
        }
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Map.Entry<String, Double> c = creditors.poll();
            Map.Entry<String, Double> d = debtors.poll();
            double settleAmount = Math.min(c.getValue(), -d.getValue());
            txns.add(new Transaction(d.getKey(), c.getKey(), Math.round(settleAmount * 100.0)/100.0));
            double cRem = Math.round((c.getValue() - settleAmount) * 100.0)/100.0;
            double dRem = Math.round((d.getValue() + settleAmount) * 100.0)/100.0;
            if (cRem > 0.009) creditors.add(new AbstractMap.SimpleEntry<>(c.getKey(), cRem));
            if (dRem < -0.009) debtors.add(new AbstractMap.SimpleEntry<>(d.getKey(), dRem));
        }
        return txns;
    }
}
