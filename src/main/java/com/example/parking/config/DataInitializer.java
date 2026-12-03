package com.example.parking.config;

import com.example.parking.entity.*;
import com.example.parking.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final ParkingSpaceRepository parkingSpaceRepository;
    private final VehicleRepository vehicleRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ReservationRepository reservationRepository;
    private final ParkingRecordRepository parkingRecordRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ParkingSpaceRepository parkingSpaceRepository,
                           VehicleRepository vehicleRepository,
                           SubscriptionRepository subscriptionRepository,
                           ReservationRepository reservationRepository,
                           ParkingRecordRepository parkingRecordRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.vehicleRepository = vehicleRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.reservationRepository = reservationRepository;
        this.parkingRecordRepository = parkingRecordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        log.info("Vérification et initialisation des comptes et données de test...");

        String encodedPassword = passwordEncoder.encode("password123");

        // 1. Ensure or update all demo user accounts with the valid BCrypt hash
        User admin = syncUser("admin@parking.com", "Administrateur Système", "+33 6 11 22 33 44", UserRole.ADMIN, encodedPassword);
        User manager = syncUser("manager@parking.com", "Claire Manager", "+33 6 22 33 44 55", UserRole.MANAGER, encodedPassword);
        User operator = syncUser("operator@parking.com", "Alexandre Opérateur", "+33 6 33 44 55 66", UserRole.OPERATOR, encodedPassword);
        User user1 = syncUser("jean.dupont@gmail.com", "Jean Dupont", "+33 6 44 55 66 77", UserRole.USER, encodedPassword);
        User user2 = syncUser("sophie.martin@yahoo.fr", "Sophie Martin", "+33 6 55 66 77 88", UserRole.USER, encodedPassword);

        // 2. Ensure parking spaces exist
        if (parkingSpaceRepository.count() == 0) {
            log.info("Création des places de parking...");
            ParkingSpace s1 = parkingSpaceRepository.save(new ParkingSpace(null, "A-01", "Zone A", SpaceType.VIP, SpaceStatus.OCCUPEE, new BigDecimal("3.50")));
            ParkingSpace s2 = parkingSpaceRepository.save(new ParkingSpace(null, "A-02", "Zone A", SpaceType.VIP, SpaceStatus.LIBRE, new BigDecimal("3.50")));
            ParkingSpace s3 = parkingSpaceRepository.save(new ParkingSpace(null, "A-03", "Zone A", SpaceType.PMR, SpaceStatus.LIBRE, new BigDecimal("2.00")));
            ParkingSpace s4 = parkingSpaceRepository.save(new ParkingSpace(null, "A-04", "Zone A", SpaceType.PMR, SpaceStatus.OCCUPEE, new BigDecimal("2.00")));
            ParkingSpace s5 = parkingSpaceRepository.save(new ParkingSpace(null, "A-05", "Zone A", SpaceType.STANDARD, SpaceStatus.RESERVEE, new BigDecimal("3.00")));
            ParkingSpace s6 = parkingSpaceRepository.save(new ParkingSpace(null, "A-06", "Zone A", SpaceType.STANDARD, SpaceStatus.LIBRE, new BigDecimal("3.00")));

            ParkingSpace s7 = parkingSpaceRepository.save(new ParkingSpace(null, "B-01", "Zone B", SpaceType.STANDARD, SpaceStatus.OCCUPEE, new BigDecimal("2.00")));
            ParkingSpace s8 = parkingSpaceRepository.save(new ParkingSpace(null, "B-02", "Zone B", SpaceType.STANDARD, SpaceStatus.LIBRE, new BigDecimal("2.00")));
            ParkingSpace s9 = parkingSpaceRepository.save(new ParkingSpace(null, "B-03", "Zone B", SpaceType.STANDARD, SpaceStatus.LIBRE, new BigDecimal("2.00")));
            ParkingSpace s10 = parkingSpaceRepository.save(new ParkingSpace(null, "B-04", "Zone B", SpaceType.STANDARD, SpaceStatus.HORS_SERVICE, new BigDecimal("2.00")));
            ParkingSpace s11 = parkingSpaceRepository.save(new ParkingSpace(null, "B-05", "Zone B", SpaceType.STANDARD, SpaceStatus.OCCUPEE, new BigDecimal("2.00")));
            ParkingSpace s12 = parkingSpaceRepository.save(new ParkingSpace(null, "B-06", "Zone B", SpaceType.STANDARD, SpaceStatus.LIBRE, new BigDecimal("2.00")));

            ParkingSpace s13 = parkingSpaceRepository.save(new ParkingSpace(null, "C-01", "Zone C", SpaceType.ABONNE, SpaceStatus.OCCUPEE, new BigDecimal("1.50")));
            ParkingSpace s14 = parkingSpaceRepository.save(new ParkingSpace(null, "C-02", "Zone C", SpaceType.ABONNE, SpaceStatus.LIBRE, new BigDecimal("1.50")));
            ParkingSpace s15 = parkingSpaceRepository.save(new ParkingSpace(null, "C-03", "Zone C", SpaceType.ABONNE, SpaceStatus.RESERVEE, new BigDecimal("1.50")));
            ParkingSpace s16 = parkingSpaceRepository.save(new ParkingSpace(null, "C-04", "Zone C", SpaceType.STANDARD, SpaceStatus.LIBRE, new BigDecimal("1.50")));
            ParkingSpace s17 = parkingSpaceRepository.save(new ParkingSpace(null, "C-05", "Zone C", SpaceType.STANDARD, SpaceStatus.LIBRE, new BigDecimal("1.50")));
            ParkingSpace s18 = parkingSpaceRepository.save(new ParkingSpace(null, "C-06", "Zone C", SpaceType.PMR, SpaceStatus.LIBRE, new BigDecimal("1.50")));

            // Vehicles
            Vehicle v1 = vehicleRepository.save(new Vehicle(null, "AB-123-CD", "Peugeot", "308", user1));
            Vehicle v2 = vehicleRepository.save(new Vehicle(null, "EF-456-GH", "Renault", "Clio V", user2));
            Vehicle v3 = vehicleRepository.save(new Vehicle(null, "IJ-789-KL", "Tesla", "Model 3", admin));
            Vehicle v4 = vehicleRepository.save(new Vehicle(null, "MN-012-OP", "Toyota", "Yaris", manager));
            Vehicle v5 = vehicleRepository.save(new Vehicle(null, "QR-345-ST", "Audi", "A4", operator));

            // Subscriptions
            subscriptionRepository.save(new Subscription(null, user1, v1, SubscriptionType.MENSUEL,
                    LocalDate.now().minusDays(5), LocalDate.now().plusDays(25), SubscriptionStatus.ACTIF, new BigDecimal("45.00")));
            subscriptionRepository.save(new Subscription(null, user2, v2, SubscriptionType.ANNUEL,
                    LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(10), SubscriptionStatus.ACTIF, new BigDecimal("450.00")));
            subscriptionRepository.save(new Subscription(null, manager, v4, SubscriptionType.JOURNALIER,
                    LocalDate.now().minusDays(2), LocalDate.now().minusDays(1), SubscriptionStatus.EXPIRE, new BigDecimal("15.00")));

            // Reservations
            reservationRepository.save(new Reservation(null, user1, v1, s5,
                    LocalDateTime.now().plusHours(1), LocalDateTime.now().plusHours(4), ReservationStatus.EN_COURS));
            reservationRepository.save(new Reservation(null, user2, v2, s15,
                    LocalDateTime.now().plusDays(1).withHour(9), LocalDateTime.now().plusDays(1).withHour(18), ReservationStatus.EN_COURS));

            // Records
            ParkingRecord rec1 = new ParkingRecord(null, v3, s1, LocalDateTime.now().minusHours(2), 180L);
            rec1.setStatus(RecordStatus.EN_COURS);
            parkingRecordRepository.save(rec1);

            ParkingRecord rec2 = new ParkingRecord(null, v4, s4, LocalDateTime.now().minusHours(1), 120L);
            rec2.setStatus(RecordStatus.EN_COURS);
            parkingRecordRepository.save(rec2);

            ParkingRecord rec3 = new ParkingRecord(null, v5, s7, LocalDateTime.now().minusMinutes(45), 60L);
            rec3.setStatus(RecordStatus.EN_COURS);
            parkingRecordRepository.save(rec3);

            ParkingRecord rec4 = new ParkingRecord(null, v1, s13, LocalDateTime.now().minusHours(3), 480L);
            rec4.setStatus(RecordStatus.EN_COURS);
            rec4.setHasActiveSubscription(true);
            parkingRecordRepository.save(rec4);

            ParkingRecord rec5 = new ParkingRecord(null, v2, s8, LocalDateTime.now().minusDays(1).minusHours(5), 180L);
            rec5.setExitTime(LocalDateTime.now().minusDays(1).minusHours(2));
            rec5.setActualDuration(180L);
            rec5.setFee(new BigDecimal("6.00"));
            rec5.setStatus(RecordStatus.TERMINE);
            parkingRecordRepository.save(rec5);
        }

        log.info("Comptes de test opérationnels avec le mot de passe 'password123' !");
    }

    private User syncUser(String email, String fullName, String phone, UserRole role, String encodedPassword) {
        return userRepository.findByEmail(email).map(existing -> {
            existing.setPassword(encodedPassword);
            existing.setRole(role);
            return userRepository.save(existing);
        }).orElseGet(() -> {
            User newUser = new User(null, fullName, email, phone, role, encodedPassword);
            return userRepository.save(newUser);
        });
    }
}
