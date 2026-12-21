package com.reboistn.foretservice.config;

import com.reboistn.foretservice.entity.*;
import com.reboistn.foretservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Données de démonstration : deux forêts et leurs secteurs, alignées sur les moyens de Ressources
 * (casernes de Zaghouan et de Jendouba). Les secteurs créés ici ne publient pas SecteurCree : Risque
 * crée l'indice d'un secteur au premier relevé météo.
 */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "foret.donnees-demo", havingValue = "true", matchIfMissing = true)
public class DonneesSecteurs implements CommandLineRunner {

    private final RegionRepository regionRepository;
    private final DelegationRepository delegationRepository;
    private final ZoneForestiereRepository foretRepository;
    private final SecteurRepository secteurRepository;
    private final PointRessourceRepository pointRepository;

    @Override
    public void run(String... args) {
        if (secteurRepository.count() > 0) {
            return;
        }
        Region zaghouan = regionRepository.save(Region.builder().nom("Région de Zaghouan").gouvernorat("Zaghouan").build());
        Delegation delZaghouan = delegationRepository.save(Delegation.builder().nom("Zaghouan").region(zaghouan).build());
        ZoneForestiere foretZaghouan = foretRepository.save(ZoneForestiere.builder()
                .nom("Forêt de Zaghouan").type(TypeZone.FORET).superficieHa(1800.0).delegation(delZaghouan).build());
        secteur("ZAG-01", "Zaghouan Nord", 36.4400, 10.1000, 2500, "Pin d'Alep", foretZaghouan);
        secteur("ZAG-02", "Zaghouan Centre", 36.4100, 10.1300, 2500, "Pin d'Alep", foretZaghouan);
        Secteur zag3 = secteur("ZAG-03", "Zaghouan Sud", 36.4200, 10.0800, 3000, "Chêne vert", foretZaghouan);
        pointRepository.save(PointRessource.builder().type(TypePoint.TOUR_DE_GUET).nom("Tour de guet Djebel Zaghouan")
                .latitude(36.4150).longitude(10.0900).secteur(zag3).build());
        pointRepository.save(PointRessource.builder().type(TypePoint.POINT_EAU).nom("Réservoir Oued el Hajar")
                .latitude(36.4250).longitude(10.0750).secteur(zag3).build());

        regionRepository.findAll().stream().filter(r -> "Jendouba".equals(r.getGouvernorat())).findFirst()
                .flatMap(r -> delegationRepository.findAll().stream()
                        .filter(d -> d.getRegion().getId().equals(r.getId())).findFirst())
                .ifPresent(del -> {
                    ZoneForestiere foretJendouba = foretRepository.save(ZoneForestiere.builder()
                            .nom("Forêt d'Aïn Draham").type(TypeZone.FORET).superficieHa(5200.0).delegation(del).build());
                    secteur("JEN-01", "Aïn Draham Est", 36.7800, 8.6900, 4000, "Chêne-liège", foretJendouba);
                });
        log.info("Données de démonstration des secteurs créées ({} secteurs).", secteurRepository.count());
    }

    private Secteur secteur(String code, String nom, double lat, double lng, double rayon, String vegetation,
                            ZoneForestiere foret) {
        return secteurRepository.save(Secteur.builder().code(code).nom(nom).latitude(lat).longitude(lng)
                .rayonM(rayon).vegetation(vegetation).foret(foret).build());
    }
}
