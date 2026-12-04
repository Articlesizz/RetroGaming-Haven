export default async function capture(page, ui) {
  const before = await ui.snapshot();
  if (!before.includes('textbox "Usuario"')) throw new Error('No se mostró el login');
  await page.getByRole('textbox', { name: 'Usuario' }).fill('admin');
  await page.getByRole('textbox', { name: 'Contraseña' }).fill(process.env.DEMO_ADMIN_PASSWORD);
  await page.getByRole('button', { name: 'INICIAR SESIÓN' }).click();
  await page.waitForURL('**/admin');
  await page.locator('main').waitFor();
  await page.screenshot({ path: 'docs/05-admin.png', fullPage: true });
  await page.reload();
  await page.waitForURL('**/admin');
  await page.getByText('Hola, Administrador').waitFor();
  return { rutaTrasRecargar: page.url(), panel: (await ui.snapshot({ full: true })).slice(0, 1800) };
}
