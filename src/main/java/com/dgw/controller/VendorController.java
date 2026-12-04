
package com.dgw.controller;

import com.dgw.dto.request.VendorRequest;
import com.dgw.dto.response.VendorResponse;
import com.dgw.service.VendorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vendors")
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @GetMapping
    public String getAllVendors(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        Page<VendorResponse> vendorPage =
                vendorService.getAllVendors(keyword, page, 10);

        model.addAttribute("vendorPage", vendorPage);
        model.addAttribute("vendors", vendorPage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", vendorPage.getTotalPages());

        return "vendor/vendors";
    }



    @GetMapping("/{vendorId}")
    public String getVendorDetails(
            @PathVariable Integer vendorId,
            Model model
    ) {
        model.addAttribute(
                "vendor",
                vendorService.getVendorById(vendorId)
        );

        return "vendor/vendor-details";
    }


}
