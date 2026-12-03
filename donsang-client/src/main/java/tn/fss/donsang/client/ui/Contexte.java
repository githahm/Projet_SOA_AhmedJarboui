package tn.fss.donsang.client.ui;

import tn.fss.donsang.client.api.RestClient;
import tn.fss.donsang.client.api.SoapClient;

/** Les deux clients distants partagés par tous les écrans. */
public record Contexte(RestClient rest, SoapClient soap) {
}
