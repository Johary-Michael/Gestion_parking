package com.example.parking.controller.web;

import com.example.parking.dto.request.ReservationRequestDTO;
import com.example.parking.dto.request.SubscriptionRequestDTO;
import com.example.parking.dto.response.ReservationResponseDTO;
import com.example.parking.dto.response.SubscriptionResponseDTO;
import com.example.parking.dto.response.UserResponseDTO;
import com.example.parking.dto.response.VehicleResponseDTO;
import com.example.parking.entity.SubscriptionStatus;
import com.example.parking.security.SecurityUtils;
import com.example.parking.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/reservations")
public class ReservationWebController {

    private final ReservationService reservationService;
    private final SubscriptionService subscriptionService;
    private final UserService userService;
    private final VehicleService vehicleService;
    private final ParkingSpaceService parkingSpaceService;

    public ReservationWebController(ReservationService reservationService,
                                   SubscriptionService subscriptionService,
                                   UserService userService,
                                   VehicleService vehicleService,
                                   ParkingSpaceService parkingSpaceService) {
        this.reservationService = reservationService;
        this.subscriptionService = subscriptionService;
        this.userService = userService;
        this.vehicleService = vehicleService;
        this.parkingSpaceService = parkingSpaceService;
    }

    @GetMapping
    public String listReservationsAndSubscriptions(@RequestParam(defaultValue = "0") int resPage,
                                                  @RequestParam(defaultValue = "0") int subPage,
                                                  Model model) {

        boolean isUserOnly = SecurityUtils.isUser();
        Long currentUserId = SecurityUtils.getCurrentUserId().orElse(null);

        Page<ReservationResponseDTO> reservationsPage;
        Page<SubscriptionResponseDTO> subscriptionsPage;
        List<VehicleResponseDTO> availableVehicles;
        List<UserResponseDTO> availableUsers;

        if (isUserOnly && currentUserId != null) {
            // ROLE_USER: show strictly their own reservations & subscriptions
            List<ReservationResponseDTO> userResList = reservationService.getReservationsByUser(currentUserId);
            reservationsPage = new PageImpl<>(userResList, PageRequest.of(0, Math.max(1, userResList.size())), userResList.size());

            List<SubscriptionResponseDTO> userSubList = subscriptionService.getActiveSubscriptionsByUser(currentUserId);
            subscriptionsPage = new PageImpl<>(userSubList, PageRequest.of(0, Math.max(1, userSubList.size())), userSubList.size());

            availableVehicles = vehicleService.getVehiclesByUserId(currentUserId);
            availableUsers = Collections.singletonList(userService.getUserById(currentUserId));
        } else {
            // ADMIN, MANAGER, OPERATOR: full view
            reservationsPage = reservationService.getAllReservations(
                    PageRequest.of(resPage, 10, Sort.by("startTime").descending()));

            subscriptionsPage = subscriptionService.getAllSubscriptions(
                    PageRequest.of(subPage, 10, Sort.by("startDate").descending()));

            availableVehicles = vehicleService.getAllVehiclesList();
            availableUsers = userService.getAllUsersList();
        }

        model.addAttribute("reservationsPage", reservationsPage);
        model.addAttribute("subscriptionsPage", subscriptionsPage);
        model.addAttribute("users", availableUsers);
        model.addAttribute("vehicles", availableVehicles);
        model.addAttribute("spaces", parkingSpaceService.getAllSpacesList());
        model.addAttribute("isUserOnly", isUserOnly);
        model.addAttribute("currentUserId", currentUserId);
        model.addAttribute("activeNav", "reservations");

        return "reservations/list";
    }

    @ModelAttribute("newReservation")
    public ReservationRequestDTO newReservation() {
        ReservationRequestDTO dto = new ReservationRequestDTO();
        if (SecurityUtils.isUser()) {
            SecurityUtils.getCurrentUserId().ifPresent(dto::setUserId);
        }
        return dto;
    }

    @ModelAttribute("newSubscription")
    public SubscriptionRequestDTO newSubscription() {
        SubscriptionRequestDTO dto = new SubscriptionRequestDTO();
        if (SecurityUtils.isUser()) {
            SecurityUtils.getCurrentUserId().ifPresent(dto::setUserId);
        }
        return dto;
    }

    @PostMapping("/create")
    public String createReservation(@Valid @ModelAttribute("newReservation") ReservationRequestDTO requestDTO,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes) {
        // Enforce current user ID for ROLE_USER
        if (SecurityUtils.isUser()) {
            SecurityUtils.getCurrentUserId().ifPresent(requestDTO::setUserId);
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/reservations";
        }
        try {
            reservationService.createReservation(requestDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Réservation effectuée avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @PostMapping("/{id}/cancel")
    public String cancelReservation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            if (SecurityUtils.isUser()) {
                ReservationResponseDTO existing = reservationService.getReservationById(id);
                Long currentUserId = SecurityUtils.getCurrentUserId().orElse(-1L);
                if (!existing.getUserId().equals(currentUserId)) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Action non autorisée sur cette réservation.");
                    return "redirect:/reservations";
                }
            }
            reservationService.cancelReservation(id);
            redirectAttributes.addFlashAttribute("successMessage", "Réservation annulée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @PostMapping("/subscriptions/create")
    public String createSubscription(@Valid @ModelAttribute("newSubscription") SubscriptionRequestDTO requestDTO,
                                     BindingResult bindingResult,
                                     RedirectAttributes redirectAttributes) {
        if (SecurityUtils.isUser()) {
            SecurityUtils.getCurrentUserId().ifPresent(requestDTO::setUserId);
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/reservations";
        }
        try {
            subscriptionService.createSubscription(requestDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Abonnement enregistré avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @PostMapping("/subscriptions/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String updateSubscriptionStatus(@PathVariable Long id,
                                           @RequestParam SubscriptionStatus status,
                                           RedirectAttributes redirectAttributes) {
        try {
            subscriptionService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Statut de l'abonnement mis à jour !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/reservations";
    }
}
