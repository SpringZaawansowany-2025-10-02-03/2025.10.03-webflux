package com.comarch.szkolenia.webflux.repository;

import com.comarch.szkolenia.webflux.model.User;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends R2dbcRepository<User, Long> {
}
