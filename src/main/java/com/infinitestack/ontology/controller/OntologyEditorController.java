package com.infinitestack.ontology.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OntologyEditorController {

    @GetMapping({"/", "/ontology-editor"})
    public String editor() {
        return "ontology-editor";
    }
}
