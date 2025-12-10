package com.unicauca.FrontManagement.utilities;

import org.springframework.stereotype.Component;

@Component
public class Translator {
    public static String stateTranslator(String stateName){
        String translatedState = "";
        System.out.println(stateName);
        switch (stateName){
            case "ApprovedFormatA":
                translatedState = "Formato A aprobado";
                break;
            case "FirstCorrectionFormatA":
                translatedState = "Primer corrección formato ";
                break;
            case "FirstReviewFormatA":
                translatedState = "Primer revisión formato A.";
                break;
            case "FirstReviewPreliminaryProject":
                translatedState = "Primer revisión de anteproyecto";
                break;
            case "RejectedFormatA":
                translatedState = "Formato A rechazado";
                break;
            case "SecondReviewFormatA":
                translatedState = "Segunda revisión formato A";
                break;
            case "SecondCorrectionFormatA":
                translatedState = "Segunda corrección formato A";
                break;
            case "ThirdReviewFormatA":
                translatedState = "Tercera revision formato A";
                break;
            case "EvaluatorsAssigned":
                translatedState = "Evaluadores Asignados";
                break;
        }

        return translatedState;
    }

    public static String typeTranslator(String type){
        String translatedType = "";
        switch (type){
            case "ProyectoInvestigacion":
                translatedType = "Proyecto investigacion";
                break;
            case "PracticaProfesional":
                translatedType = "Practica profesional";
                break;

        }

        return translatedType;
    }
}
