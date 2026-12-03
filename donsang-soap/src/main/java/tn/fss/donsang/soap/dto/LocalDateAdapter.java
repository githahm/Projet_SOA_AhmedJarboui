package tn.fss.donsang.soap.dto;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

import java.time.LocalDate;

/** JAXB ne connaît pas java.time : cet adaptateur convertit LocalDate <-> "AAAA-MM-JJ" (xs:date). */
public class LocalDateAdapter extends XmlAdapter<String, LocalDate> {

    @Override
    public LocalDate unmarshal(String v) {
        return v == null || v.isBlank() ? null : LocalDate.parse(v.trim());
    }

    @Override
    public String marshal(LocalDate v) {
        return v == null ? null : v.toString();
    }
}
