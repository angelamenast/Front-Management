package com.unicauca.FrontManagement.controllers;

import com.unicauca.FrontManagement.entity.DegreeProject;
import com.unicauca.FrontManagement.entity.Person;
import com.unicauca.FrontManagement.entity.Professor;
import com.unicauca.FrontManagement.services.DegreeProjectService;
import com.unicauca.FrontManagement.services.ProfessorService;
import com.unicauca.FrontManagement.utilities.Navigation;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AssignEvaluatorsController {

    @FXML
    private Button btnUpload;

    @FXML
    private ComboBox<Professor> cbxEvaluator;

    @FXML
    private ComboBox<Professor> cbxEvaluator2;

    @Autowired
    private ProfessorService professorService;

    @Autowired
    private DegreeProjectService projectService;

    private Person person;
    private DegreeProject originalProject;

    public void initializeComboBox(){
        try {
            // 1. Obtener todos los profesores
            List<Professor> professors = professorService.listProfessors();

            // 2. Filtrar: excluir director y codirectores
            List<Professor> filtered = professors.stream()
                    .filter(p -> !p.getId().equals(originalProject.getDirector().getId())) // excluir director
                    .filter(p -> originalProject.getCodirectors().stream()
                            .noneMatch(c -> c.getId().equals(p.getId()))) // excluir codirectores
                    .collect(Collectors.toList());

            // 3. Asignar la lista filtrada a los ComboBox
            cbxEvaluator.setItems(FXCollections.observableArrayList(filtered));
            cbxEvaluator2.setItems(FXCollections.observableArrayList(filtered));

            // 4. Configurar cellFactory
            cbxEvaluator.setCellFactory(param -> new ListCell<Professor>() {
                @Override
                protected void updateItem(Professor prof, boolean empty) {
                    super.updateItem(prof, empty);
                    setText((empty || prof == null) ? null : prof.getName() + " " + prof.getLastName());
                }
            });

            cbxEvaluator2.setCellFactory(param -> new ListCell<Professor>() {
                @Override
                protected void updateItem(Professor prof, boolean empty) {
                    super.updateItem(prof, empty);
                    setText((empty || prof == null) ? null : prof.getName() + " " + prof.getLastName());
                }
            });

            // 5. Configurar converter
            cbxEvaluator.setConverter(new javafx.util.StringConverter<Professor>() {
                @Override
                public String toString(Professor prof) {
                    return prof == null ? "" : prof.getName() + " " + prof.getLastName();
                }

                @Override
                public Professor fromString(String string) {
                    return cbxEvaluator.getItems().stream()
                            .filter(p -> (p.getName() + " " + p.getLastName()).equals(string))
                            .findFirst().orElse(null);
                }
            });

            cbxEvaluator2.setConverter(new javafx.util.StringConverter<Professor>() {
                @Override
                public String toString(Professor prof) {
                    return prof == null ? "" : prof.getName() + " " + prof.getLastName();
                }

                @Override
                public Professor fromString(String string) {
                    return cbxEvaluator2.getItems().stream()
                            .filter(p -> (p.getName() + " " + p.getLastName()).equals(string))
                            .findFirst().orElse(null);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Navigation.showAlert("Error", "Error al cargar profesores: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public void setDegreeProject(DegreeProject originalProject, Person person) {
        this.originalProject = originalProject;
        this.person = person;
        initializeComboBox();
    }

    @FXML
    void eventClickBtnUpload(MouseEvent event) {
        List<Professor> evaluators = new ArrayList<>();

        Professor evaluator1 = cbxEvaluator.getValue();
        Professor evaluator2 = cbxEvaluator2.getValue();

        if(evaluator1 == null || evaluator2 == null){
            Navigation.showAlert("Warning", "No se han seleccionado evaluadores. ", Alert.AlertType.WARNING);
            return;
        }

        evaluators.add(evaluator1);
        evaluators.add(evaluator2);

        originalProject.setEvaluators(evaluators);

        try {
            projectService.assignEvaluators(originalProject);
        }catch(Exception e){
            Navigation.showAlert("Error", "Error al asignar evaluadores: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        returnPreviousScreen();

    }

    @FXML
    void eventClickBtnCancel(MouseEvent event) {
        returnPreviousScreen();
    }

    public void returnPreviousScreen(){
        DepartamentHeadDashboardController controller = Navigation.getController("DepartamentHeadDashboard");
        AnchorPane anchorPaneCentral = controller.getAnchrPane();
        ListPreliminaryProjectController listPreliminaryController = Navigation.loadInAnchorPane(anchorPaneCentral, "ListPreliminaryProject");
        listPreliminaryController.setPerson(this.person);
    }

}
