package com.example.parking.controller.web;

import com.example.parking.dto.request.ParkingSpaceRequestDTO;
import com.example.parking.dto.response.ParkingSpaceResponseDTO;
import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;
import com.example.parking.service.ParkingSpaceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/spaces")
public class ParkingSpaceWebController {

    private final ParkingSpaceService parkingSpaceService;

    public ParkingSpaceWebController(ParkingSpaceService parkingSpaceService) {
        this.parkingSpaceService = parkingSpaceService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String listSpaces(@RequestParam(required = false) String zone,
                             @RequestParam(required = false) SpaceType type,
                             @RequestParam(required = false) SpaceStatus status,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "15") int size,
                             Model model) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("spaceNumber").ascending());
        Page<ParkingSpaceResponseDTO> spacesPage = parkingSpaceService.filterSpaces(zone, type, status, pageRequest);

        model.addAttribute("spacesPage", spacesPage);
        model.addAttribute("allZones", parkingSpaceService.getAllZones());
        model.addAttribute("selectedZone", zone);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("newSpace", new ParkingSpaceRequestDTO());
        model.addAttribute("activeNav", "spaces");

        return "spaces/list";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createSpace(@Valid @ModelAttribute("newSpace") ParkingSpaceRequestDTO requestDTO,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/spaces";
        }
        try {
            parkingSpaceService.createSpace(requestDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Place de parking créée avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/spaces";
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam SpaceStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            parkingSpaceService.updateSpaceStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Statut de la place modifié avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/spaces";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteSpace(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            parkingSpaceService.deleteSpace(id);
            redirectAttributes.addFlashAttribute("successMessage", "Place supprimée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/spaces";
    }
}
