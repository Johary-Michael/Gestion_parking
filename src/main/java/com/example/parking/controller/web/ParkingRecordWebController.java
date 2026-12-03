package com.example.parking.controller.web;

import com.example.parking.dto.request.ParkingEntryRequestDTO;
import com.example.parking.dto.request.ParkingExitRequestDTO;
import com.example.parking.dto.response.ParkingRecordResponseDTO;
import com.example.parking.service.ParkingRecordService;
import com.example.parking.service.ParkingSpaceService;
import com.example.parking.service.UserService;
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
@RequestMapping("/records")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
public class ParkingRecordWebController {

    private final ParkingRecordService parkingRecordService;
    private final ParkingSpaceService parkingSpaceService;
    private final UserService userService;

    public ParkingRecordWebController(ParkingRecordService parkingRecordService,
                                     ParkingSpaceService parkingSpaceService,
                                     UserService userService) {
        this.parkingRecordService = parkingRecordService;
        this.parkingSpaceService = parkingSpaceService;
        this.userService = userService;
    }

    @GetMapping
    public String listEntriesExits(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  Model model) {

        Page<ParkingRecordResponseDTO> recordsPage = parkingRecordService.getAllRecords(
                PageRequest.of(page, size, Sort.by("entryTime").descending()));

        model.addAttribute("activeRecords", parkingRecordService.getActiveRecords());
        model.addAttribute("recordsPage", recordsPage);
        model.addAttribute("spaces", parkingSpaceService.getAllSpacesList());
        model.addAttribute("zones", parkingSpaceService.getAllZones());
        model.addAttribute("users", userService.getAllUsersList());
        model.addAttribute("entryRequest", new ParkingEntryRequestDTO());
        model.addAttribute("exitRequest", new ParkingExitRequestDTO());
        model.addAttribute("activeNav", "records");

        return "records/entries-exits";
    }

    @PostMapping("/entry")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public String registerEntry(@Valid @ModelAttribute("entryRequest") ParkingEntryRequestDTO requestDTO,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/records";
        }
        try {
            ParkingRecordResponseDTO record = parkingRecordService.registerEntry(requestDTO);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Entrée autorisée pour le véhicule " + record.getRegistrationNumber()
                            + " sur la place " + record.getSpaceNumber() + " (" + record.getSpaceZone() + ") !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/records";
    }

    @PostMapping("/exit")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public String registerExit(@Valid @ModelAttribute("exitRequest") ParkingExitRequestDTO requestDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/records";
        }
        try {
            ParkingRecordResponseDTO record = parkingRecordService.registerExit(requestDTO);

            StringBuilder msg = new StringBuilder();
            msg.append("Sortie validée pour le véhicule ").append(record.getRegistrationNumber())
               .append(". Place ").append(record.getSpaceNumber()).append(" libérée. ")
               .append("Durée: ").append(record.getFormattedDuration()).append(". ");

            if (record.getOverstayMinutes() != null && record.getOverstayMinutes() > 0) {
                msg.append("Dépassement: ").append(record.getOverstayMinutes()).append(" min (Majoration: ")
                   .append(record.getOverstayFee()).append(" Ar). ");
            }

            if (Boolean.TRUE.equals(record.getHasActiveSubscription())) {
                msg.append("Abonnement actif appliqué. ");
            }

            msg.append("Montant total facturé: ").append(record.getFee()).append(" Ar.");

            redirectAttributes.addFlashAttribute("successMessage", msg.toString());
            redirectAttributes.addFlashAttribute("exitSummary", record);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/records";
    }
}
