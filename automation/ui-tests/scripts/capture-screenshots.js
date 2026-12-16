import { chromium } from "@playwright/test";
import fs from "node:fs";

const baseURL = "http://127.0.0.1:5173";
const outputDir = "D:\\freelance\\Apointment Booking System\\docs\\screenshots";
fs.mkdirSync(outputDir, { recursive: true });

async function capture(page, name) {
  await page.screenshot({
    path: `${outputDir}\\${name}.png`,
    fullPage: true,
  });
}

const customerEmail = "phase9.customer@example.test";
const customerPassword = "Phase9CustomerAa1";
const adminEmail = "phase9.admin@example.test";
const adminPassword = "Phase9AdminAa1";

const browser = await chromium.launch({ headless: true });

const publicContext = await browser.newContext({ viewport: { width: 1440, height: 1000 } });
const publicPage = await publicContext.newPage();

await publicPage.goto(`${baseURL}/`);
await capture(publicPage, "01-home");

await publicPage.goto(`${baseURL}/register`);
await capture(publicPage, "02-registration");

await publicPage.goto(`${baseURL}/login`);
await capture(publicPage, "03-login");

await publicPage.goto(`${baseURL}/services`);
await publicPage.getByRole("heading", { name: "Initial Consultation" }).waitFor();
await capture(publicPage, "05-services");

await publicPage.goto(`${baseURL}/services/1`);
await publicPage.getByRole("heading", { name: "Initial Consultation", exact: true }).waitFor();
await capture(publicPage, "05-service-details");

await publicPage.goto(`${baseURL}/login`);
await publicPage.getByLabel("Email address").fill(customerEmail);
await publicPage.getByLabel("Password").fill(customerPassword);
await publicPage.getByRole("button", { name: "Sign in" }).click();
await publicPage.waitForURL(/\/dashboard$/);
await capture(publicPage, "04-customer-dashboard");

await publicPage.goto(`${baseURL}/book/1`);
await publicPage.getByLabel("Appointment date").fill("2026-12-18");
await publicPage.getByRole("button", { name: "11:00 AM" }).waitFor();
await capture(publicPage, "06-appointment-booking");
await publicPage.getByRole("button", { name: "11:00 AM" }).click();
await publicPage.getByLabel("Notes").fill("Screenshot and integration verification");
await publicPage.getByRole("button", { name: "Request appointment" }).click();
await publicPage.getByRole("heading", { name: "You're on the calendar." }).waitFor();
await capture(publicPage, "07-booking-confirmation");

await publicPage.goto(`${baseURL}/appointments`);
await publicPage.getByRole("heading", { name: "My appointments", exact: true }).waitFor();
await capture(publicPage, "08-appointment-history");

await publicPage.goto(`${baseURL}/history`);
await publicPage.getByRole("heading", { name: "Appointment history", exact: true }).waitFor();
await capture(publicPage, "09-history");

await publicPage.goto(`${baseURL}/login`);
await publicPage.getByLabel("Email address").fill(adminEmail);
await publicPage.getByLabel("Password").fill(adminPassword);
await publicPage.getByRole("button", { name: "Sign in" }).click();
await publicPage.waitForURL(/\/admin$/);
await capture(publicPage, "10-admin-dashboard");

await publicPage.goto(`${baseURL}/admin/services`);
await publicPage.getByRole("heading", { name: "Services", exact: true }).waitFor();
await capture(publicPage, "11-admin-services");

await publicPage.goto(`${baseURL}/admin/appointments`);
await publicPage.getByRole("heading", { name: "Appointments", exact: true }).waitFor();
await capture(publicPage, "12-admin-appointments");

await publicPage.goto(`${baseURL}/admin/availability`);
await publicPage.getByRole("heading", { name: "Availability", exact: true }).waitFor();
await capture(publicPage, "13-admin-availability");

await publicPage.goto(`${baseURL}/admin/customers`);
await publicPage.getByRole("heading", { name: "Customers", exact: true }).waitFor();
await capture(publicPage, "14-admin-customers");

await publicContext.close();

const mobileContext = await browser.newContext({
  viewport: { width: 390, height: 844 },
  isMobile: true,
});
const mobilePage = await mobileContext.newPage();
await mobilePage.goto(`${baseURL}/services`);
await mobilePage.getByRole("heading", { name: "Services", exact: true }).waitFor();
await capture(mobilePage, "15-mobile-services");
await mobileContext.close();

await browser.close();
console.log(outputDir);
