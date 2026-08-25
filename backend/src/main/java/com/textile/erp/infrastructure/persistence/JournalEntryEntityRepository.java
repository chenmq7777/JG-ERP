package com.textile.erp.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface JournalEntryEntityRepository extends JpaRepository<JournalEntryEntity, String> {
}
