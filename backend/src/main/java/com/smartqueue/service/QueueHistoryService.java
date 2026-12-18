package com.smartqueue.service;

import org.springframework.stereotype.Service;

import com.smartqueue.entity.Counter;
import com.smartqueue.entity.QueueHistory;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.entity.User;
import com.smartqueue.repository.QueueHistoryRepository;

/** Writes one audit row for every token status change. */
@Service
public class QueueHistoryService {

    private final QueueHistoryRepository repository;

    public QueueHistoryService(QueueHistoryRepository repository) {
        this.repository = repository;
    }

    public void log(Token token, TokenStatus from, TokenStatus to, Counter counter, User actedBy, String note) {
        QueueHistory h = new QueueHistory();
        h.setToken(token);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setCounter(counter);
        h.setActedBy(actedBy);
        h.setNote(note);
        repository.save(h);
    }
}
