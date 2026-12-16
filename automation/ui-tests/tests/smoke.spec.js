import { test, expect } from "@playwright/test";

test("browse services and validate unauthorized admin route", async ({ page }) => {
  await page.goto("/services");
  await expect(page.getByRole("heading", { name: "Services", exact: true })).toBeVisible();
  await expect(page.getByRole("heading", { name: "Initial Consultation" })).toBeVisible();

  await page.goto("/admin");
  await expect(page).toHaveURL(/\/admin\/login$/);
  await expect(page.getByRole("heading", { name: "Admin sign in" })).toBeVisible();
});

test("reject invalid customer registration", async ({ page }) => {
  await page.goto("/register");
  await page.getByLabel("Full name").fill("Automated Customer");
  await page.getByLabel("Email address").fill("not-an-email");
  await page.getByLabel("Password").fill("weak");
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page).toHaveURL(/\/register$/);
});

test("customer can register and reach dashboard", async ({ page }) => {
  const suffix = Date.now();
  await page.goto("/register");
  await page.getByLabel("Full name").fill("Phase Seven Customer");
  await page.getByLabel("Email address").fill(`phase7.ui.${suffix}@example.test`);
  await page.getByLabel("Password").fill("Phase7CustomerAa1");
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page).toHaveURL(/\/dashboard$/);
  await expect(page.getByText("YOUR DAYBOOK", { exact: true })).toBeVisible();
  await expect(page.getByRole("heading", { name: /Good to see you,/ })).toBeVisible();
});

test("customer can log out and login again", async ({ page }) => {
  const suffix = Date.now();
  const email = `phase7.login.${suffix}@example.test`;

  await page.goto("/register");
  await page.getByLabel("Full name").fill("Phase Seven Login Customer");
  await page.getByLabel("Email address").fill(email);
  await page.getByLabel("Password").fill("Phase7LoginAa1");
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page).toHaveURL(/\/dashboard$/);

  await page.getByRole("button", { name: "Log out" }).click();
  await page.goto("/login");
  await page.getByLabel("Email address").fill(email);
  await page.getByLabel("Password").fill("Phase7LoginAa1");
  await page.getByRole("button", { name: "Sign in" }).click();
  await expect(page).toHaveURL(/\/dashboard$/);
});
