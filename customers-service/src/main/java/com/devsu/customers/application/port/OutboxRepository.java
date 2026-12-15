package com.devsu.customers.application.port;

import com.devsu.customers.application.service.CustomerLifecycleEvent;

public interface OutboxRepository {

    void add(CustomerLifecycleEvent event);
}
