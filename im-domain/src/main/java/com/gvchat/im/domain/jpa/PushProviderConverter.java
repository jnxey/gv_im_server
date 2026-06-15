package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.PushProvider;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PushProviderConverter extends StringValueEnumConverter<PushProvider> {
    public PushProviderConverter() {
        super(PushProvider.class);
    }
}