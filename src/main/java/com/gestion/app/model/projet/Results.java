package com.gestion.app.model.projet;

import lombok.Getter;

@Getter
public enum Results{

    R1("R1", "PRODUIT", "Les magasins de stockage sont construits"),
    R2("R2", "PRODUIT", "Les marchés ruraux sont construits, réhabilités et/ou modernisés"),
    R3("R3", "PRODUIT", "Les parcs de vaccination sont construits"),
    R4("R4", "PRODUIT", "Les pistes sont réhabilitées ou entretenues"),
    R5("R5", "PRODUIT", "Les sols sont emblavés avec des semences améliorées"),
    R6("R6", "PRODUIT", "Les sols sont emblavés avec des cultures maraichères"),
    R7("R7", "PRODUIT", "Les unités de production animale sont mises en place"),
    R8("R8", "PRODUIT", "Les producteurs sont formés sur les techniques agricoles et animales, les capacités des responsables territoriaux sont renforcées"),
    R9("R9", "PRODUIT", "Les OP sont créées / consolidées"),
    R10("R10", "PRODUIT", "Les cantines et jardins scolaires sont mis en place / renforcés"),
    R11("R11", "PRODUIT", "Les périmètres maraichers sont aménagés"),
    R12("R12", "PRODUIT", "Les fermes intégrées sont aménagées"),
    R13("R13", "PRODUIT", "Les plateformes, les unités de transformation, les mini laiteries, les petits équipements de transformation sont fonctionnels"),
    R14("R14", "PRODUIT", "Les TPE, MPME sont créés ou consolidés"),
    R15("R15", "PRODUIT", "Les TPE, MPME sont mises à niveau et/ou soutenues"),
    R16("R16", "PRODUIT", "Les micro projets ont intégré la dimension environnementale"),
    R17("R17", "EFFET", "Productions végétales et animales dans la zone d’influence des pistes accrus"),
    R18("R18", "EFFET", "Emplois crées dans et autour des chaines de valeur accrus"),
    R19("R19", "EFFET", "Revenus tirés de la production, de la transformation et de la commercialisation des produits des chaines de valeur augmentés"),
    R20("R20", "EFFET", "Accès aux services socioéconomiques de base et aux zones de production amélioré");
    private final String code;
    private final String niveau;
    private final String libelle;

    Results(String code, String niveau, String libelle ) {
        this.code = code;
        this.niveau = niveau;
        this.libelle = libelle;
    }

    public static Results  fromCode(String code) {
        for (Results result : values()) {
            if (result.code.equalsIgnoreCase(code)) {
                return result;
            }
        }
        throw new IllegalArgumentException("Code inconnu : " + code);
    }
}
