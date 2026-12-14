import http from "k6/http";
import { check, sleep } from "k6";

const PROVIDERS = ["AIRTEL_MONEY", "MY_NITA", "AMANATA", "VISA"];
const MERCHANDS = ["boutique-niamey", "marche-wadata", "marche-katako"];
const CURRENCIES = ["XAF", "EUR"];

const pick = (list) => list[Math.floor(Math.random() * list.length)];
const payload = () =>
    JSON.stringify({
        amount: Math.floor(Math.random() * 900) + 10,
        currency: pick(CURRENCIES),
        merchantId: pick(MERCHANDS),
        provider: pick(PROVIDERS),
    });

export const options = {
    // Define the number of iterations for the test
    iterations: 10000,
    vus: 300,
    duration: "3m",
    thresholds: {
        http_req_duration: ["p(95)<500"],
        checks: ["rate>0.99"],
    },
};
export default function () {
    const res = http.post(
        "http://host.docker.internal:8080/api/transactions",
        payload(),
        {
            headers: { "Content-Type": "application/json" },
            tags: { name: "POST /api/transactions" },
        },
    );

    check(res, {
        "status is 200 or 502": (r) => r.status == 200 || r.status == 502,
        indentifiant: (r) => r.json("id") !== undefined,
    });
    // Sleep for 1 second to simulate real-world usage
    sleep(1);
}
