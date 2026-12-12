package org.example.service;

import org.example.BoardingPass;
import org.example.enumClasses.Clasa;

import java.util.Optional;
import java.util.PriorityQueue;

public class BoardingGateService {
    private final PriorityQueue<BoardingPass> queue = new PriorityQueue<>((a, b) -> {
        int difference = Integer.compare(level(a), level(b));
        if (difference != 0) {
            return difference;
        }
        return Integer.compare(a.seat(), b.seat());
    });

    private static int level(BoardingPass ticket) {
        if (ticket.clasa() != Clasa.ECONOMY || ticket.assistance()) {
            return 0;
        }
        if (ticket.priority()) {
            return 1;
        }
        return 2;
    }

    public void addToQueue(BoardingPass ticket) {
        queue.add(ticket);
    }

    public Optional<BoardingPass> boardNext() {
        return Optional.ofNullable(queue.poll());
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
