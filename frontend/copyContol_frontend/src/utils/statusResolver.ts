/**
 * Handles an HTTP response and throws an error if the response status is 401 (Unauthorized).
 * If unauthorized, it attempts to extract a message from the response body and alerts the user.
 *
 * @param {Response} response - The fetch API response object to process.
 * @throws {Error} If the response status is 401 (Unauthorized).
 */
export async function resolveResponse(response: Response) {
        if (response.status === 401) {
            let message = "Unauthorized";
                const errorData = await response.json();
                message = errorData?.message || message;
            alert(message);
            throw new Error(`Request failed with status ${response.status}`);
        }

}
