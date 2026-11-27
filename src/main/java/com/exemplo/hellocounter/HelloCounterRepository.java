package com.exemplo.hellocounter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HelloCounterRepository extends JpaRepository<HelloCounter, Long> {

    /**
     * Incrementa o contador e devolve o novo valor em UM único comando SQL.
     * Na primeira chamada a linha não existe, então ela é criada com total = 1.
     * Por ser atômico no banco, funciona mesmo com várias réplicas do Pod
     * recebendo chamadas ao mesmo tempo (nenhum incremento se perde).
     */
    @Query(value = """
            INSERT INTO hello_counter (id, total) VALUES (1, 1)
            ON CONFLICT (id) DO UPDATE SET total = hello_counter.total + 1
            RETURNING total
            """, nativeQuery = true)
    long incrementAndGet();
}
