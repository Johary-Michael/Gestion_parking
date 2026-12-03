package com.example.parking.controller.web;

import com.example.parking.dto.response.ParkingSpaceResponseDTO;
import com.example.parking.entity.SpaceStatus;
import com.example.parking.service.ParkingSpaceService;
import com.example.parking.service.StatisticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ParkingMapWebController {

    private final ParkingSpaceService parkingSpaceService;
    private final StatisticsService statisticsService;

    public ParkingMapWebController(ParkingSpaceService parkingSpaceService,
                                   StatisticsService statisticsService) {
        this.parkingSpaceService = parkingSpaceService;
        this.statisticsService = statisticsService;
    }

    @GetMapping("/parking/map")
    public String parkingMap(@RequestParam(required = false) String zone,
                             @RequestParam(required = false) SpaceStatus status,
                             Model model) {
        List<ParkingSpaceResponseDTO> allSpaces = parkingSpaceService.getAllSpacesList();

        List<ParkingSpaceResponseDTO> filtered = allSpaces.stream()
                .filter(s -> (zone == null || zone.isBlank() || s.getZone().equalsIgnoreCase(zone)))
                .filter(s -> (status == null || s.getStatus() == status))
                .collect(Collectors.toList());

        // Group by zone for organized 2D visual layout
        Map<String, List<ParkingSpaceResponseDTO>> spacesByZone = filtered.stream()
                .collect(Collectors.groupingBy(ParkingSpaceResponseDTO::getZone));

        model.addAttribute("spacesByZone", spacesByZone);
        model.addAttribute("allZones", parkingSpaceService.getAllZones());
        model.addAttribute("occupancy", statisticsService.getOccupancyStats());
        model.addAttribute("selectedZone", zone);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("activeNav", "map");

        return "parking/map";
    }

    @PostMapping("/parking/map/spaces/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public String quickUpdateStatus(@PathVariable Long id,
                                    @RequestParam SpaceStatus status,
                                    RedirectAttributes redirectAttributes) {
        try {
            parkingSpaceService.updateSpaceStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Statut de la place mis à jour avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/parking/map";
    }
}
