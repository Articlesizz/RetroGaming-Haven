export default async function capture(page) {
  await page.setViewportSize({ width: 1280, height: 800 });
  await page.locator(process.env.CAPTURE_WAIT).first().waitFor();
  await page.screenshot({ path: process.env.CAPTURE_TARGET, fullPage: false });
  return { title: await page.title(), visible: await page.locator(process.env.CAPTURE_WAIT).count() };
}
