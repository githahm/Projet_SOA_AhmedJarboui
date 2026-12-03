package tn.fss.donsang.soap.service;

import jakarta.jws.WebService;
import tn.fss.donsang.metier.CompatibiliteMetier;
import tn.fss.donsang.metier.DonMetier;
import tn.fss.donsang.metier.DonSangException;
import tn.fss.donsang.metier.EligibiliteMetier;
import tn.fss.donsang.model.Don;
import tn.fss.donsang.model.Donneur;
import tn.fss.donsang.model.Enums.TypeDon;
import tn.fss.donsang.soap.dto.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implémentation du service SOAP (couche service).
 * Elle ne contient pas de règle métier : elle délègue à la couche métier (donsang-core)
 * puis convertit les résultats en objets JAXB et les exceptions métier en SOAP Fault.
 */
@WebService(
        endpointInterface = "tn.fss.donsang.soap.service.IServiceDonSang",
        serviceName = "ServiceDonSangService",
        portName = "ServiceDonSangPort",
        targetNamespace = IServiceDonSang.NS)
public class ServiceDonSang implements IServiceDonSang {

    private static final Logger LOG = Logger.getLogger(ServiceDonSang.class.getName());

    private final EligibiliteMetier eligibiliteMetier = new EligibiliteMetier();
    private final CompatibiliteMetier compatibiliteMetier = new CompatibiliteMetier();
    private final DonMetier donMetier = new DonMetier();

    @Override
    public Eligibilite verifierEligibilite(String cin, TypeDon typeDon) throws DonSangFault {
        return executer(() -> {
            EligibiliteMetier.Resultat r = eligibiliteMetier.evaluerParCin(exigerCin(cin), typeDon);
            Eligibilite e = new Eligibilite();
            e.setCin(r.donneur().getCin());
            e.setNomComplet(r.donneur().getNomComplet());
            e.setGroupeSanguin(r.donneur().getGroupeSanguin().getLibelle());
            e.setTypeDon(r.typeDon());
            e.setDateEvaluee(r.dateEvaluee());
            e.setEligible(r.eligible());
            e.getMotifs().addAll(r.motifs());
            e.setProchaineDatePossible(r.prochaineDate());
            return e;
        });
    }

    @Override
    public Compatibilite verifierCompatibilite(String groupeDonneur, String groupeReceveur) throws DonSangFault {
        return executer(() -> {
            CompatibiliteMetier.Resultat r = compatibiliteMetier.verifier(groupeDonneur, groupeReceveur);
            Compatibilite c = new Compatibilite();
            c.setGroupeDonneur(r.donneur().getLibelle());
            c.setGroupeReceveur(r.receveur().getLibelle());
            c.setCompatible(r.compatible());
            c.setExplication(r.explication());
            r.receveur().donneursCompatibles().forEach(g -> c.getGroupesDonneursAcceptes().add(g.getLibelle()));
            return c;
        });
    }

    @Override
    public List<DonneurInfo> trouverDonneursCompatibles(String groupeReceveur, String ville) throws DonSangFault {
        return executer(() -> compatibiliteMetier.donneursMobilisables(groupeReceveur, ville).stream()
                .map(ServiceDonSang::versInfo)
                .toList());
    }

    @Override
    public ProchainDon calculerProchaineDateDon(String cin, TypeDon typeDon) throws DonSangFault {
        return executer(() -> {
            TypeDon type = typeDon == null ? TypeDon.SANG_TOTAL : typeDon;
            EligibiliteMetier.Resultat r = eligibiliteMetier.evaluerParCin(exigerCin(cin), type);
            LocalDate dernier = donMetier.listerParDonneur(r.donneur().getId()).stream()
                    .filter(d -> d.getTypeDon() == type)
                    .map(Don::getDateDon)
                    .findFirst().orElse(null);

            ProchainDon p = new ProchainDon();
            p.setCin(r.donneur().getCin());
            p.setTypeDon(type);
            p.setDateDernierDon(dernier);
            p.setProchaineDate(r.prochaineDate());
            if (r.eligible()) {
                p.setJoursRestants(0);
                p.setMessage(r.donneur().getNomComplet() + " peut donner dès aujourd'hui.");
            } else if (r.prochaineDate() == null) {
                p.setJoursRestants(-1);
                p.setMessage("Aucun don possible : " + String.join(" ; ", r.motifs()));
            } else {
                long jours = ChronoUnit.DAYS.between(LocalDate.now(), r.prochaineDate());
                p.setJoursRestants(jours);
                p.setMessage("Prochain don " + type + " possible le " + r.prochaineDate() + " (dans " + jours + " jours).");
            }
            return p;
        });
    }

    @Override
    public AttestationDon genererAttestationDon(long idDon) throws DonSangFault {
        return executer(() -> {
            Don don = donMetier.trouver(idDon);
            Donneur d = don.getDonneur();
            AttestationDon a = new AttestationDon();
            a.setNumero(String.format("ATT-%d-%06d", don.getDateDon().getYear(), don.getId()));
            a.setDonneur(d.getNomComplet());
            a.setCin(d.getCin());
            a.setGroupeSanguin(d.getGroupeSanguin().getLibelle());
            a.setCentre(don.getCentre().getNom());
            a.setVilleCentre(don.getCentre().getVille());
            a.setDateDon(don.getDateDon());
            a.setTypeDon(don.getTypeDon());
            a.setVolumeMl(don.getVolumeMl());
            a.setDateEmission(LocalDate.now());
            a.setMessage("Le réseau de transfusion sanguine certifie que " + d.getNomComplet()
                    + " a effectué un don " + libelle(don.getTypeDon()) + " de " + don.getVolumeMl()
                    + " ml le " + don.getDateDon() + ". Merci pour ce geste qui sauve des vies.");
            return a;
        });
    }

    // ------------------------------------------------------------------ utilitaires

    /** Exécute l'appel métier et traduit toute exception en SOAP Fault typé. */
    private <T> T executer(Supplier<T> appel) throws DonSangFault {
        try {
            return appel.get();
        } catch (DonSangException e) {
            throw new DonSangFault(e.getMessage(), new FaultInfo(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique dans le service SOAP", e);
            String msg = "Erreur technique côté serveur : " + e.getClass().getSimpleName();
            throw new DonSangFault(msg, new FaultInfo("ERREUR_TECHNIQUE", msg, List.of(String.valueOf(e.getMessage()))), e);
        }
    }

    private static String exigerCin(String cin) {
        if (cin == null || !cin.trim().matches("\\d{8}")) {
            throw new DonSangException.DonneesInvalides("cin doit contenir exactement 8 chiffres (reçu : '" + cin + "')");
        }
        return cin.trim();
    }

    private static DonneurInfo versInfo(Donneur d) {
        DonneurInfo i = new DonneurInfo();
        i.setId(d.getId());
        i.setCin(d.getCin());
        i.setNom(d.getNom());
        i.setPrenom(d.getPrenom());
        i.setGroupeSanguin(d.getGroupeSanguin().getLibelle());
        i.setVille(d.getVille());
        i.setTelephone(d.getTelephone());
        return i;
    }

    private static String libelle(TypeDon t) {
        return switch (t) {
            case SANG_TOTAL -> "de sang total";
            case PLASMA -> "de plasma";
            case PLAQUETTES -> "de plaquettes";
        };
    }
}
