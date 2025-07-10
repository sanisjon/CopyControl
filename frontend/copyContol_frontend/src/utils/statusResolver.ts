export async function resolveResponse(response: Response) {
        if (response.status === 401) {
            let message = "Unauthorized";
                const errorData = await response.json();
                message = errorData?.message || message;
            alert(message);
            throw new Error(`Request failed with status ${response.status}`);
        }

}
