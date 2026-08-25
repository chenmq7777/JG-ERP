package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.JournalEntry;
import com.textile.erp.domain.JournalLine;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "journal_entries")
public class JournalEntryEntity {

    @Id
    @Column(name = "entry_no", nullable = false, length = 64)
    private String entryNo;

    @Column(name = "accounting_date", nullable = false)
    private LocalDate accountingDate;

    @Column(name = "source_type", nullable = false, length = 64)
    private String sourceType;

    @Column(name = "source_no", nullable = false, length = 64)
    private String sourceNo;

    @Convert(converter = JournalLineListJsonConverter.class)
    @Column(name = "lines_json", nullable = false, columnDefinition = "longtext")
    private List<JournalLine> lines;

    protected JournalEntryEntity() {
    }

    static JournalEntryEntity fromDomain(JournalEntry entry) {
        JournalEntryEntity entity = new JournalEntryEntity();
        entity.entryNo = entry.entryNo();
        entity.accountingDate = entry.accountingDate();
        entity.sourceType = entry.sourceType();
        entity.sourceNo = entry.sourceNo();
        entity.lines = entry.lines();
        return entity;
    }

    JournalEntry toDomain() {
        return new JournalEntry(entryNo, accountingDate, sourceType, sourceNo, lines == null ? List.of() : lines);
    }
}
