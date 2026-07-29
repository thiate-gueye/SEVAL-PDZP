package com.gestion.app.model.projet;

import lombok.Getter;

@Getter
public enum Results{

    R1("R1",  "Les pistes de désenclavements sont fonctionnelles"),
    R2("R2",  "Les périmètres maraichers  sont opérationnelles"),
    R3("R3",  "Les fermes mis en valeur sont opérationnelles"),
    R4("R4",  "Les infrastructures de stockage, de production et de commercialisation sont opérationnelles"),
    R5("R5", "Les coopératives et les CGE des pistes sont mis en place, appuyés et fonctionnelles "),
    R6("R6", "Les unité de transformation et de conditionnement (UTC) des produits agricoles sont fonctionnelles"),
    R7("R7", "Les unités de productions animales sont fonctionnelles"),
    R8("R8", "Les MPME pour femmes et jeunes appuyées et fonctionnelles"),
    R9("R9", "Les initiatives d'amélioration de la qualité nutritionnelle des aliments pour ménages sont développées"),
    R10("R10",  "Les plantations forestières et fruitières sont réalisées"),
    R11("R11", "Les capacités des acteurs et responsables territoriaux sont renforcées"),
    R12("R12",  "Les Technologies pour la Transformation de l'Agriculture Africaine (TAAT) sont élaborées");

    private final String code;
    private final String libelle;

    Results(String code, String libelle ) {
        this.code = code;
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
