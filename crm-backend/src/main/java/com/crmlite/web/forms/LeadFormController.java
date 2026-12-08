package com.crmlite.web.forms;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import com.crmlite.common.Constant;

@Controller
@RequestMapping(Constant.FORM_PATH + "/{form-id}")
public class LeadFormController {

    private final WebLeadFomService formService;
    

    public LeadFormController(WebLeadFomService formService) {
        this.formService = formService;
    }

    @GetMapping
    public String getForm(@PathVariable("form-id") String id, Model model) {
        FormWrapper wrapper = formService.loadForm(id);
        model.addAttribute("leadForm", wrapper.form());
        model.addAttribute("organization", wrapper.organization());
        return Constant.FORM_TEMPLATE_NAME;
    }

    @PostMapping
    public String submitForm(
            @PathVariable("form-id") String formId,
            @RequestParam Map<String, String> submittedValues,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            formService.submitForm(formId, submittedValues);
            redirectAttributes.addFlashAttribute("submitted", true);
            return "redirect:" + Constant.FORM_PATH + "/" + formId;
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode().value() != HttpStatus.BAD_REQUEST.value()) {
                throw exception;
            }

            FormWrapper wrapper = formService.loadForm(formId);
            model.addAttribute("leadForm", wrapper.form());
            model.addAttribute("organization", wrapper.organization());
            model.addAttribute("submissionError", exception.getReason());
            model.addAttribute("submittedValues", submittedValues);
            return Constant.FORM_TEMPLATE_NAME;
        }
    }


}
