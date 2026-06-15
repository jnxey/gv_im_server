package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.ReportStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ReportStatusConverter extends StringValueEnumConverter<ReportStatus> {
    public ReportStatusConverter() {
        super(ReportStatus.class);
    }
}