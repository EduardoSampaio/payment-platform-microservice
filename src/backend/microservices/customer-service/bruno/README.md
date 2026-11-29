# Customer Service Bruno Collection

Open the `bruno` directory in Bruno and select the `local` environment.

The collection targets `http://localhost:8080` by default. Change `baseUrl` in
`environments/local.bru` if the service uses a different host or port.

`Create Customer` returns the new customer UUID in its response body. Copy that
value into the `customerId` environment variable before running the details,
update, block, or unblock requests.

The API documentation is available at `{{baseUrl}}/swagger-ui.html`.
