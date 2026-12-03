package top.productivitytools.spendings.webapi.controllers;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MBankRawEmailControllerTest {

    @Test
    void deleteRemovesDerivedRowsInSafeOrderAndReturnsCounts() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.update(contains("UPDATE mbank_statement_operations"), eq(4747L))).thenReturn(1);
        when(jdbc.update(eq("DELETE FROM account_balances WHERE raw_email_id = ?"), eq(4747L))).thenReturn(2);
        when(jdbc.update(eq("DELETE FROM card_authorizations WHERE raw_email_id = ?"), eq(4747L))).thenReturn(3);
        when(jdbc.update(eq("DELETE FROM spendings WHERE raw_email_id = ?"), eq(4747L))).thenReturn(42);
        when(jdbc.update(eq("DELETE FROM mbank_raw_emails WHERE id = ?"), eq(4747L))).thenReturn(1);

        MBankRawEmailController controller = new MBankRawEmailController(jdbc);
        var response = controller.delete(4747L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of(
                "id", 4747L,
                "deletedSpendings", 42,
                "deletedBalances", 2,
                "deletedAuthorizations", 3
        ), response.getBody());

        InOrder order = inOrder(jdbc);
        order.verify(jdbc).update(contains("UPDATE mbank_statement_operations"), eq(4747L));
        order.verify(jdbc).update(eq("DELETE FROM account_balances WHERE raw_email_id = ?"), eq(4747L));
        order.verify(jdbc).update(eq("DELETE FROM card_authorizations WHERE raw_email_id = ?"), eq(4747L));
        order.verify(jdbc).update(eq("DELETE FROM spendings WHERE raw_email_id = ?"), eq(4747L));
        order.verify(jdbc).update(eq("DELETE FROM mbank_raw_emails WHERE id = ?"), eq(4747L));
    }

    @Test
    void deleteReturnsNotFoundWhenEmailDoesNotExist() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.update(eq("DELETE FROM mbank_raw_emails WHERE id = ?"), eq(9999L))).thenReturn(0);

        MBankRawEmailController controller = new MBankRawEmailController(jdbc);
        var response = controller.delete(9999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
