function encodeBasicAuth(username, password) {
  const bytes = new TextEncoder().encode(`${username}:${password}`);
  let binary = "";

  bytes.forEach((byte) => {
    binary += String.fromCharCode(byte);
  });

  return `Basic ${btoa(binary)}`;
}

export async function apiRequest(
  path,
  { username, password, method = "GET", body } = {}
) {
  if (!username || !password) {
    throw new Error("Enter your API username and password.");
  }

  const headers = {
    Authorization: encodeBasicAuth(username, password),
    Accept: "application/json",
  };

  const options = {
    method,
    headers,
  };

  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }

  const response = await fetch(path, options);
  const responseText = await response.text();

  let data = null;

  if (responseText) {
    try {
      data = JSON.parse(responseText);
    } catch {
      data = responseText;
    }
  }

  if (!response.ok) {
    const message =
      typeof data === "object" && data !== null
        ? data.message || data.error || JSON.stringify(data)
        : data || `HTTP error ${response.status}`;

    throw new Error(`${response.status}: ${message}`);
  }

  return data;
}
