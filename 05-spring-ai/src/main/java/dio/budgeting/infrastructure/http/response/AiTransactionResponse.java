package dio.budgeting.infrastructure.http.response;

/**
 * JSON response returned by the AI audio transaction endpoint.
 */
public record AiTransactionResponse(String transcription, String message) {
}
