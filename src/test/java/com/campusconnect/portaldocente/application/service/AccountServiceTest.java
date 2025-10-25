package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.AccountBalanceDto;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.TeacherAccountBalance;
import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.TeacherAccountBalanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private TeacherContext teacherContext;
    @Mock
    private TeacherAccountBalanceRepository accountBalanceRepository;

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        PortalDocenteProperties properties = new PortalDocenteProperties();
        properties.setTimeZone("America/Argentina/Buenos_Aires");
        accountService = new AccountService(teacherContext, properties);
    }

    @Test
    @DisplayName("Devuelve el saldo del docente autenticado con dos decimales")
    void getBalanceReturnsTeacherBalance() {
        when(teacherContext.requireTeacherId()).thenReturn(1000L);
        TeacherAccountBalance entity = new TeacherAccountBalance();
        entity.setTeacherId(1000L);
        entity.setBalance(new BigDecimal("15430.50"));
        entity.setUpdatedAt(OffsetDateTime.parse("2025-10-13T10:15:30+00:00"));
        when(accountBalanceRepository.findById(1000L)).thenReturn(Optional.of(entity));

        AccountBalanceDto dto = accountService.getBalance();

        assertEquals(new BigDecimal("15430.50"), dto.balance());
    }

    @Test
    @DisplayName("Lanza error 404 si el saldo no existe")
    void getBalanceThrowsWhenMissing() {
        when(teacherContext.requireTeacherId()).thenReturn(9999L);
        when(accountBalanceRepository.findById(9999L)).thenReturn(Optional.empty());

        PortalDocenteException exception = assertThrows(PortalDocenteException.class, accountService::getBalance);
        assertEquals(ErrorCode.RESOURCE_NOT_FOUND, exception.getErrorCode());
    }
}

