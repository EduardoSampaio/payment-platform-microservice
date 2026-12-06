# Customer Service Bruno Collection

Open the `bruno` directory in Bruno and select the `local` environment.

The collection targets `http://localhost:8101` by default. Change `baseUrl` in
`environments/local.bru` if the service uses a different host or port.

`Create Customer` returns the new customer UUID in its response body and saves
it to `customerId` automatically. If needed, copy the UUID into that environment
variable before running the details or update requests.

All customer requests use the versioned `/api/v1/customers` base path. The
interactive API documentation is available at `{{baseUrl}}/swagger-ui.html`;
the OpenAPI JSON is at `{{baseUrl}}/v3/api-docs`.
