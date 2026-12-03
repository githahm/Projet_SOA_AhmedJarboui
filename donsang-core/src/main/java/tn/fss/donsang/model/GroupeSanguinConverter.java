package tn.fss.donsang.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Stocke le groupe sanguin en base sous sa forme lisible ("O-") plutôt que "O_NEG". */
@Converter(autoApply = true)
public class GroupeSanguinConverter implements AttributeConverter<GroupeSanguin, String> {

    @Override
    public String convertToDatabaseColumn(GroupeSanguin groupe) {
        return groupe == null ? null : groupe.getLibelle();
    }

    @Override
    public GroupeSanguin convertToEntityAttribute(String valeur) {
        return valeur == null ? null : GroupeSanguin.fromLibelle(valeur);
    }
}
