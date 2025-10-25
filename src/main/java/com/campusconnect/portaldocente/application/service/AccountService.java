package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.AccountBalanceDto;
import com.campusconnect.portaldocente.application.dto.BalanceTopUpResponse;
import com.campusconnect.portaldocente.application.dto.CanteenReservationDto;
import com.campusconnect.portaldocente.application.dto.StoreOrderDto;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final TeacherContext teacherContext;
    private final ZoneId zoneId;
    private final ConcurrentMap<Long, AccountBalanceState> balances = new ConcurrentHashMap<>();

    private static final BigDecimal DEFAULT_BALANCE = new BigDecimal("12500.50");

    public AccountService(
            TeacherContext teacherContext,
            com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties properties
    ) {
        this.teacherContext = teacherContext;
        this.zoneId = ZoneId.of(properties.getTimeZone());
    }

    @Transactional(readOnly = true)
    public AccountBalanceDto getBalance() {
        Long teacherId = teacherContext.requireTeacherId();
        AccountBalanceState state = balances.computeIfAbsent(teacherId, this::createDefaultState);
        return new AccountBalanceDto(state.balance);
    }

    @Transactional
    public BalanceTopUpResponse topUpBalance(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        Long teacherId = teacherContext.requireTeacherId();
        AccountBalanceState state = balances.compute(teacherId, (id, current) -> {
            AccountBalanceState base = current != null ? current : createDefaultState(id);
            BigDecimal newBalance = base.balance.add(amount);
            return new AccountBalanceState(newBalance);
        });
        return new BalanceTopUpResponse("Recarga realizada con éxito", state.balance);
    }

    @Transactional(readOnly = true)
    public List<CanteenReservationDto> getCanteenReservations() {
        teacherContext.requireTeacherId();
        return List.of(
                new CanteenReservationDto(1001L,
                        OffsetDateTime.now(zoneId).plusDays(1).withHour(12),
                        "Menu ejecutivo", "Campus Central", "RESERVADO"),
                new CanteenReservationDto(1002L,
                        OffsetDateTime.now(zoneId).minusDays(2).withHour(13),
                        "Menu vegetariano", "Campus Sur", "CONSUMIDO")
        );
    }

    @Transactional(readOnly = true)
    public List<StoreOrderDto> getStoreOrders() {
        teacherContext.requireTeacherId();
        return List.of(
                new StoreOrderDto(2001L, OffsetDateTime.now(zoneId).minusDays(3),
                        new BigDecimal("4500"), "ENTREGADO",
                        List.of(new StoreOrderDto.StoreOrderItemDto("Campera UNIV", 1, new BigDecimal("4500")))),
                new StoreOrderDto(2002L, OffsetDateTime.now(zoneId).minusDays(10),
                        new BigDecimal("1200"), "EN_PREPARACION",
                        List.of(new StoreOrderDto.StoreOrderItemDto("Cuaderno A4", 2, new BigDecimal("600"))))
        );
    }

    public String exportReservationsCsv(List<CanteenReservationDto> reservations) {
        String header = "reservationId,scheduledAt,menu,campus,status";
        String rows = reservations.stream()
                .map(r -> String.join(",",
                        String.valueOf(r.reservationId()),
                        r.scheduledAt().toString(),
                        escape(r.menu()),
                        escape(r.campus()),
                        r.status()))
                .collect(Collectors.joining("\n"));
        return header + "\n" + rows;
    }

    public String exportStoreOrdersCsv(List<StoreOrderDto> orders) {
        String header = "orderId,placedAt,total,status,items";
        String rows = orders.stream()
                .map(o -> String.join(",",
                        String.valueOf(o.orderId()),
                        o.placedAt().toString(),
                        o.total().toPlainString(),
                        o.status(),
                        escape(o.items().stream()
                                .map(item -> item.quantity() + "x " + item.product())
                                .collect(Collectors.joining(";")))))
                .collect(Collectors.joining("\n"));
        return header + "\n" + rows;
    }

    private String escape(String value) {
        if (value == null) return "";
        String sanitized = value.replace("\"", "''");
        if (sanitized.contains(",")) {
            return '"' + sanitized + '"';
        }
        return sanitized;
    }

    private AccountBalanceState createDefaultState(Long ignored) {
        return new AccountBalanceState(DEFAULT_BALANCE);
    }

    private record AccountBalanceState(BigDecimal balance) {}
}
