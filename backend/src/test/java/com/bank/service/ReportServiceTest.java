package com.bank.service;

import com.bank.dto.ReportDTO;
import com.bank.entity.Account;
import com.bank.entity.AccountType;
import com.bank.entity.Client;
import com.bank.entity.Transaction;
import com.bank.entity.TransactionType;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.ClientRepository;
import com.bank.repository.TransactionRepository;
import com.bank.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportServiceImpl")
class ReportServiceTest {

    private static final String CLIENT_ID = "joselema";

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    private Client client;
    private Account savings;
    private Account checking;

    @BeforeEach
    void setUp() {
        client = Client.builder()
                .clientId(CLIENT_ID)
                .name("Jose Lema")
                .gender("M")
                .age(35)
                .identification("0102030405")
                .address("Otavalo sn y principal")
                .phone("098254785")
                .password("hashed")
                .status(true)
                .build();

        savings = Account.builder()
                .id(1L)
                .accountNumber("478758")
                .accountType(AccountType.AHORRO)
                .initialBalance(new BigDecimal("2000.00"))
                .availableBalance(new BigDecimal("1425.00"))
                .status(true)
                .client(client)
                .build();

        checking = Account.builder()
                .id(2L)
                .accountNumber("585545")
                .accountType(AccountType.CORRIENTE)
                .initialBalance(new BigDecimal("1000.00"))
                .availableBalance(new BigDecimal("1700.00"))
                .status(true)
                .client(client)
                .build();
    }

    private Transaction transact(Account account, TransactionType type, String amount,
                                 String balance, LocalDateTime date) {
        return Transaction.builder()
                .id(System.nanoTime())
                .account(account)
                .transactionType(type)
                .amount(new BigDecimal(amount))
                .balance(new BigDecimal(balance))
                .date(date)
                .build();
    }

    // =====================================================================
    // generate(...) → resumen JSON + PDF base64
    // =====================================================================
    @Nested
    @DisplayName("generate(clientId, from, to)")
    class Generate {

        @Test
        @DisplayName("calcula totales de creditos y debitos correctamente")
        void should_compute_totals_for_credits_and_debits() {
            LocalDate from = LocalDate.of(2026, 5, 1);
            LocalDate to   = LocalDate.of(2026, 5, 5);

            // Convencion del proyecto: el monto del RETIRO se almacena en negativo
            List<Transaction> data = List.of(
                    transact(savings,  TransactionType.DEPOSITO, "600.00", "2600.00",
                            LocalDateTime.of(2026, 5, 2, 10, 30)),
                    transact(savings,  TransactionType.RETIRO,   "-575.00", "2025.00",
                            LocalDateTime.of(2026, 5, 3, 14, 15)),
                    transact(checking, TransactionType.DEPOSITO, "150.00",  "1150.00",
                            LocalDateTime.of(2026, 5, 4,  9,  0)),
                    transact(checking, TransactionType.RETIRO,   "-540.00", "610.00",
                            LocalDateTime.of(2026, 5, 5, 16, 45))
            );

            when(clientRepository.findByClientId(CLIENT_ID)).thenReturn(Optional.of(client));
            when(transactionRepository.reportAccountStatement(eq(CLIENT_ID),
                    any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(data);

            ReportDTO.StatusAcountResponse response = reportService.generate(CLIENT_ID, from, to);

            ReportDTO.Resume resume = response.report();
            assertThat(resume.client()).isEqualTo("Jose Lema");
            assertThat(resume.from()).isEqualTo(from);
            assertThat(resume.to()).isEqualTo(to);
            assertThat(resume.totalCredits()).isEqualByComparingTo("750.00");  // 600 + 150
            assertThat(resume.totalDebits()).isEqualByComparingTo("1115.00");  // |−575| + |−540|
            assertThat(resume.transactions()).hasSize(4);

            // PDF en base64 generado y no vacio
            assertThat(response.pdfBase64()).isNotBlank();
            byte[] pdf = Base64.getDecoder().decode(response.pdfBase64());
            assertThat(pdf).isNotEmpty();
            // Cabecera PDF: %PDF-
            assertThat(new String(pdf, 0, 5)).isEqualTo("%PDF-");
        }

        @Test
        @DisplayName("usa rango semi-abierto [from, to.plusDays(1)) al consultar el repositorio")
        void should_use_half_open_range_when_querying_repository() {
            LocalDate from = LocalDate.of(2026, 5, 1);
            LocalDate to   = LocalDate.of(2026, 5, 5);

            when(clientRepository.findByClientId(CLIENT_ID)).thenReturn(Optional.of(client));
            when(transactionRepository.reportAccountStatement(eq(CLIENT_ID),
                    any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of());

            reportService.generate(CLIENT_ID, from, to);

            ArgumentCaptor<LocalDateTime> startCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
            ArgumentCaptor<LocalDateTime> endCaptor   = ArgumentCaptor.forClass(LocalDateTime.class);

            verify(transactionRepository).reportAccountStatement(eq(CLIENT_ID),
                    startCaptor.capture(), endCaptor.capture());

            // from inclusivo: inicio del primer dia
            assertThat(startCaptor.getValue())
                    .isEqualTo(LocalDateTime.of(2026, 5, 1, 0, 0));
            // to exclusivo: inicio del dia siguiente al ultimo
            assertThat(endCaptor.getValue())
                    .isEqualTo(LocalDateTime.of(2026, 5, 6, 0, 0));
        }

        @Test
        @DisplayName("retorna totales en cero cuando el cliente no tiene movimientos en el periodo")
        void should_return_zero_totals_when_no_transactions() {
            when(clientRepository.findByClientId(CLIENT_ID)).thenReturn(Optional.of(client));
            when(transactionRepository.reportAccountStatement(eq(CLIENT_ID),
                    any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of());

            ReportDTO.StatusAcountResponse response = reportService.generate(
                    CLIENT_ID, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 5));

            assertThat(response.report().totalCredits()).isEqualByComparingTo("0.00");
            assertThat(response.report().totalDebits()).isEqualByComparingTo("0.00");
            assertThat(response.report().transactions()).isEmpty();
            // Aun sin movimientos, debe entregarse un PDF valido
            assertThat(response.pdfBase64()).isNotBlank();
        }

        @Test
        @DisplayName("lanza ResourceNotFoundException cuando el cliente no existe")
        void should_throw_when_client_not_found() {
            when(clientRepository.findByClientId("xxx")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reportService.generate(
                    "xxx", LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 5)))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Cliente no encontrado")
                    .hasMessageContaining("xxx");
        }

        @Test
        @DisplayName("mapea cada movimiento al detalle con datos de la cuenta y del cliente")
        void should_map_each_transaction_detail() {
            LocalDateTime when = LocalDateTime.of(2026, 5, 2, 10, 30);
            List<Transaction> data = List.of(
                    transact(savings, TransactionType.DEPOSITO, "600.00", "2600.00", when));

            when(clientRepository.findByClientId(CLIENT_ID)).thenReturn(Optional.of(client));
            when(transactionRepository.reportAccountStatement(eq(CLIENT_ID),
                    any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(data);

            ReportDTO.StatusAcountResponse response = reportService.generate(
                    CLIENT_ID, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 5));

            assertThat(response.report().transactions()).singleElement()
                    .satisfies(detail -> {
                        assertThat(detail.date()).isEqualTo(when);
                        assertThat(detail.client()).isEqualTo("Jose Lema");
                        assertThat(detail.accountNumber()).isEqualTo("478758");
                        assertThat(detail.accountType()).isEqualTo(AccountType.AHORRO);
                        assertThat(detail.initialBalance()).isEqualByComparingTo("2000.00");
                        assertThat(detail.status()).isTrue();
                        assertThat(detail.transactionType()).isEqualTo(TransactionType.DEPOSITO);
                        assertThat(detail.amount()).isEqualByComparingTo("600.00");
                        assertThat(detail.balance()).isEqualByComparingTo("2600.00");
                    });
        }
    }

    // =====================================================================
    // generatePdf(...) → byte[]
    // =====================================================================
    @Nested
    @DisplayName("generatePdf(clientId, from, to)")
    class GeneratePdf {

        @Test
        @DisplayName("retorna un PDF valido (cabecera %PDF-) cuando hay movimientos")
        void should_return_valid_pdf_bytes() {
            List<Transaction> data = List.of(
                    transact(savings, TransactionType.DEPOSITO, "600.00", "2600.00",
                            LocalDateTime.of(2026, 5, 2, 10, 30)),
                    transact(savings, TransactionType.RETIRO,   "-575.00", "2025.00",
                            LocalDateTime.of(2026, 5, 3, 14, 15))
            );
            when(clientRepository.findByClientId(CLIENT_ID)).thenReturn(Optional.of(client));
            when(transactionRepository.reportAccountStatement(eq(CLIENT_ID),
                    any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(data);

            byte[] pdf = reportService.generatePdf(CLIENT_ID,
                    LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 5));

            assertThat(pdf).isNotEmpty();
            assertThat(new String(pdf, 0, 5)).isEqualTo("%PDF-");
        }

        @Test
        @DisplayName("genera un PDF aun cuando no hay movimientos en el periodo")
        void should_return_pdf_even_without_transactions() {
            when(clientRepository.findByClientId(CLIENT_ID)).thenReturn(Optional.of(client));
            when(transactionRepository.reportAccountStatement(eq(CLIENT_ID),
                    any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of());

            byte[] pdf = reportService.generatePdf(CLIENT_ID,
                    LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 5));

            assertThat(pdf).isNotEmpty();
            assertThat(new String(pdf, 0, 5)).isEqualTo("%PDF-");
        }

        @Test
        @DisplayName("propaga ResourceNotFoundException si el cliente no existe")
        void should_throw_when_client_not_found() {
            when(clientRepository.findByClientId("xxx")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reportService.generatePdf(
                    "xxx", LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 5)))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
