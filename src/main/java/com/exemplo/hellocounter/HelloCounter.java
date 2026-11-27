package com.exemplo.hellocounter;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tabela com uma única linha (id = 1) que guarda quantas vezes /hello foi chamado.
 * A tabela é criada automaticamente pelo Hibernate (spring.jpa.hibernate.ddl-auto=update).
 */
@Entity
@Table(name = "hello_counter")
public class HelloCounter {

    @Id
    private Long id;

    private long total;

    protected HelloCounter() {
    }

    public Long getId() {
        return id;
    }

    public long getTotal() {
        return total;
    }
}
