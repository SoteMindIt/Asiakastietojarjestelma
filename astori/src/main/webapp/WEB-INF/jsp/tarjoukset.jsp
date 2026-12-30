<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
	<%@ taglib prefix="c" uri="jakarta.tags.core" %>
		<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
			<!DOCTYPE html>
			<html lang="fi">

			<head>
				<meta charset="UTF-8">
				<meta name="viewport" content="width=device-width, initial-scale=1.0">
				<title>Tarjouslaskenta - ${asiakas.nimi}</title>
				<!-- Käytetään paikallista Bootstrapia -->
				<link href="${pageContext.request.contextPath}/resources/bootstrap.min.css" rel="stylesheet" />
				<style>
					body {
						background-color: #f8f9fa;
					}

					.main-card {
						background: white;
						border-radius: 8px;
						padding: 25px;
						box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
					}

					.summary-box {
						background: #f1f3f5;
						border-radius: 6px;
						padding: 15px;
						max-width: 350px;
						margin-left: auto;
					}
				</style>
			</head>

			<body>

				<!-- YLÄPALKKI -->
				<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4 shadow-sm">
					<div class="container">
						<a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/">Astori</a>

						<div class="navbar-nav me-auto">
							<a class="nav-link" href="${pageContext.request.contextPath}/">Etusivu</a>
							<a class="nav-link" href="${pageContext.request.contextPath}/asiakkaat">Asiakkaat</a>
							<a class="nav-link" href="${pageContext.request.contextPath}/yhteistyotahot">Yhteistyötahot</a>
							<a class="nav-link" href="${pageContext.request.contextPath}/asetukset">Asetukset</a>
							<a class="nav-link" href="${pageContext.request.contextPath}/raportit">Raportit</a>
							<a class="nav-link" href="${pageContext.request.contextPath}/kalenteri">Kalenteri</a>
						</div>

						<div class="d-flex align-items-center">
							<span class="navbar-text text-white me-3">Käyttäjä:
								<strong>${kirjautunutKayttaja}</strong></span>
							<a href="${pageContext.request.contextPath}/logout"
								class="btn btn-outline-danger btn-sm">Kirjaudu ulos</a>
						</div>
					</div>
				</nav>

				<div class="container py-2">

					<c:if test="${not empty virheViesti}">
						<div class="alert alert-danger alert-dismissible fade show fw-bold mb-3" role="alert">
							${virheViesti}</div>
					</c:if>

					<!-- TAKAISIN-LINKKI -->
					<div class="mb-3">
						<a class="btn btn-link p-0 text-decoration-none"
							href="${pageContext.request.contextPath}/asiakas/${asiakas.id}">&larr;
							Takaisin asiakasprofiiliin</a>
					</div>

					<div class="main-card border mb-4">
						<span class="text-muted small">Asiakkaan tarjoushallinta</span>
						<h1 class="text-dark fw-bold mb-3">${asiakas.nimi}</h1>

						<h3 id="aiemmat-tarjoukset" class="fw-bold h5 text-secondary mt-4 mb-3">Aiemmat tarjoukset</h3>
						<c:choose>
							<c:when test="${empty tarjoukset}">
								<div class="alert alert-info">Ei aiempia tallennettuja tarjouksia tälle asiakkaalle.
								</div>
							</c:when>
							<c:otherwise>
								<div class="table-responsive">
									<table class="table table-striped align-middle border">
										<thead class="table-light">
											<tr>
												<th>Tarjousnumero</th>
												<th>Päivämäärä</th>
												<th>Voimassaolo</th>
												<th>Tila</th>
												<th>Veroton (€)</th>
												<th>ALV (€)</th>
												<th>Loppusumma (€)</th>
												<th>Toiminnot</th>
											</tr>
										</thead>
										<tbody>
											<c:forEach items="${tarjoukset}" var="t">
												<tr>
													<td><strong>${t.tarjousNumero}</strong></td>
													<td>${t.pvm}</td>
													<td>${t.voimassaoloPvm}</td>
													<td>
														<c:choose>
															<c:when test="${t.hyvaksytty}"><span class="badge text-bg-success">Hyväksytty</span></c:when>
															<c:otherwise><span class="badge text-bg-secondary">Avoin</span></c:otherwise>
														</c:choose>
													</td>
													<td>
														<fmt:formatNumber value="${t.verotonYhteensa}"
															pattern="#,##0.00 €" />
													</td>
													<td>
														<fmt:formatNumber value="${t.alvYhteensa}"
															pattern="#,##0.00 €" />
													</td>
													<td><strong class="text-success">
															<fmt:formatNumber value="${t.verollinenYhteensa}"
																pattern="#,##0.00 €" />
														</strong></td>
													<td>
														<div class="d-flex gap-2">
															<a class="btn btn-sm btn-outline-primary"
																href="${pageContext.request.contextPath}/tarjous/${t.id}">Tarkastele</a>
															<a class="btn btn-sm btn-outline-secondary"
																href="${pageContext.request.contextPath}/tarjous/${t.id}/muokkaa">Muokkaa</a>
															<a class="btn btn-sm btn-primary fw-bold"
																href="${pageContext.request.contextPath}/tarjous/${t.id}/lataa-pdf">Lataa
																PDF</a>
															<form
																action="${pageContext.request.contextPath}/tarjous/${t.id}/poista"
																method="post" style="display: inline;"
																onsubmit="return confirm('Haluatko varmasti poistaa tarjouksen ${t.tarjousNumero}?');">
																<button type="submit"
																	class="btn btn-sm btn-danger fw-bold">Poista</button>
															</form>
														</div>
													</td>
												</tr>
											</c:forEach>
										</tbody>
									</table>
								</div>
							</c:otherwise>
						</c:choose>
					</div>

					<!-- UUDEN TARJOUKSEN LASKENTA JA LUONTI -->
					<div class="main-card border">
						<h3 class="fw-bold h4 mb-4 text-dark">
							<c:choose><c:when test="${not empty muokattavaTarjous}">Muokkaa tarjousta ${muokattavaTarjous.tarjousNumero}</c:when><c:otherwise>Luo uusi tarjouslaskelma</c:otherwise></c:choose>
						</h3>
						<c:choose>
							<c:when test="${not empty muokattavaTarjous}">
								<c:set var="tarjousLomakkeenOsoite" value="${pageContext.request.contextPath}/tarjous/${muokattavaTarjous.id}/muokkaa" />
							</c:when>
							<c:otherwise>
								<c:set var="tarjousLomakkeenOsoite" value="${pageContext.request.contextPath}/asiakkaat/${asiakas.id}/tarjoukset/tallenna" />
							</c:otherwise>
						</c:choose>
						<form action="${tarjousLomakkeenOsoite}" method="post">

							<div class="row g-3 mb-4">
								<div class="col-md-6">
									<label class="form-label fw-bold">Tarjousnumero:</label>
									<input type="text" class="form-control" name="tarjousNumero" required
										placeholder="esim. T-2026-001" value="${muokattavaTarjous.tarjousNumero}">
								</div>
								<div class="col-md-6">
									<label class="form-label fw-bold">Voimassaolopäivä:</label>
									<input type="date" class="form-control" name="voimassaoloPvm" required
										value="${muokattavaTarjous.voimassaoloPvm}">
								</div>
							</div>

							<div class="mb-4">
								<label class="form-label fw-bold">Tarjouksen kuvaus / Lisätiedot:</label>
								<textarea class="form-control" name="lisatiedot" rows="4"
									placeholder="Kirjoita tähän tarkempi kuvaus palvelun sisällöstä, aikataulusta tai muista ehdoista..."><c:out value="${muokattavaTarjous.lisatiedot}" /></textarea>
							</div>

							<h4 class="fw-bold h5 mb-3 text-secondary">Tarjousrivit</h4>
							<div class="table-responsive">
								<table class="table border" id="rivit-table">
									<thead class="table-light">
										<tr>
											<th>Valitse tuote rekisteristä / Kirjoita nimi</th>
											<th style="width: 120px;">Määrä</th>
											<th style="width: 140px;">Yksikköhinta</th>
											<th style="width: 130px;">Hinnoitteluyksikkö</th>
											<th style="width: 130px;">ALV %</th>
											<th style="width: 100px;">Toiminnot</th>
										</tr>
									</thead>
									<tbody>
										<c:choose>
											<c:when test="${not empty muokattavaTarjous}">
												<c:forEach var="muokattavaRivi" items="${muokattavaTarjous.rivit}">
													<c:set var="tuoteLoytyy" value="false" />
													<c:forEach var="rekisteriTuote" items="${tuoteLista}">
														<c:if test="${rekisteriTuote.nimi == muokattavaRivi.tuotteenNimi}">
															<c:set var="tuoteLoytyy" value="true" />
														</c:if>
													</c:forEach>
													<tr>
														<td>
															<select class="form-select" name="tuote[]" required onchange="paivitaRivinHinta(this)">
																<option value="" data-hinta="0">-- Valitse tuote --</option>
																<c:if test="${not tuoteLoytyy}">
																	<option value="${muokattavaRivi.tuotteenNimi}" data-hinta="${muokattavaRivi.yksikkohinta}" data-yksikko="${muokattavaRivi.yksikko}" selected><c:out value="${muokattavaRivi.tuotteenNimi}" /> (tarjouksen oma rivi)</option>
																</c:if>
																<c:forEach var="tuote" items="${tuoteLista}">
																	<option value="${tuote.nimi}" data-hinta="${tuote.hinta}" data-yksikko="${tuote.yksikko}" ${tuote.nimi == muokattavaRivi.tuotteenNimi ? 'selected' : ''}>
																		<c:out value="${tuote.nimi}" /> (${tuote.hinta} € / ${tuote.yksikko.lyhenne})</option>
																</c:forEach>
															</select>
														</td>
														<td><input type="number" class="form-control" name="maara[]" value="${muokattavaRivi.maara}" step="any" required oninput="laskeYhteissummat()"></td>
														<td><input type="number" class="form-control" name="hinta[]" value="${muokattavaRivi.yksikkohinta}" step="any" required oninput="laskeYhteissummat()"></td>
														<td>
															<select class="form-select" name="yksikko[]" required>
																<c:forEach var="yksikko" items="${tuoteYksikot}">
																	<option value="${yksikko}" ${muokattavaRivi.yksikko == yksikko ? 'selected' : ''}>${yksikko.lyhenne}</option>
																</c:forEach>
															</select>
														</td>
														<td>
															<select class="form-select" name="alv[]" onchange="laskeYhteissummat()">
																<option value="25.5" ${muokattavaRivi.alvProsentti == 25.5 ? 'selected' : ''}>25.5 %</option>
																<option value="14.0" ${muokattavaRivi.alvProsentti == 14.0 ? 'selected' : ''}>14.0 %</option>
																<option value="10.0" ${muokattavaRivi.alvProsentti == 10.0 ? 'selected' : ''}>10.0 %</option>
																<option value="0.0" ${muokattavaRivi.alvProsentti == 0.0 ? 'selected' : ''}>0.0 %</option>
															</select>
														</td>
														<td><button type="button" class="btn btn-outline-danger w-100" onclick="poistaRivi(this)">Poista</button></td>
													</tr>
												</c:forEach>
											</c:when>
											<c:otherwise>
												<tr>
													<td>
														<select class="form-select" name="tuote[]" required onchange="paivitaRivinHinta(this)">
															<option value="" data-hinta="0">-- Valitse tuote --</option>
															<c:forEach var="tuote" items="${tuoteLista}">
																<option value="${tuote.nimi}" data-hinta="${tuote.hinta}" data-yksikko="${tuote.yksikko}"><c:out value="${tuote.nimi}" /> (${tuote.hinta} € / ${tuote.yksikko.lyhenne})</option>
															</c:forEach>
														</select>
													</td>
													<td><input type="number" class="form-control" name="maara[]" value="1" step="any" required oninput="laskeYhteissummat()"></td>
													<td><input type="number" class="form-control" name="hinta[]" step="any" required oninput="laskeYhteissummat()"></td>
													<td>
														<select class="form-select" name="yksikko[]" required>
															<c:forEach var="yksikko" items="${tuoteYksikot}">
																<option value="${yksikko}">${yksikko.lyhenne}</option>
															</c:forEach>
														</select>
													</td>
													<td>
														<select class="form-select" name="alv[]" onchange="laskeYhteissummat()">
															<option value="25.5">25.5 %</option>
															<option value="14.0">14.0 %</option>
															<option value="10.0">10.0 %</option>
															<option value="0.0">0.0 %</option>
														</select>
													</td>
													<td><button type="button" class="btn btn-outline-danger w-100" onclick="poistaRivi(this)">Poista</button></td>
												</tr>
											</c:otherwise>
										</c:choose>
									</tbody>
								</table>
							</div>

							<div class="d-flex justify-content-between align-items-start mt-3">
								<!-- TÄSTÄ ALKAA UUSI SIVUTETTU JA KORJATTU PÄIVITYS -->
								<div class="d-flex justify-content-between align-items-start flex-wrap gap-3 mt-3">
									<button type="button" class="btn btn-outline-primary fw-bold rounded-pill px-4"
										onclick="lisaaRivi()">
										➕ Lisää uusi rivi
									</button>

									<div class="d-flex flex-wrap justify-content-end gap-3">
										<div id="summa-yksikoittain" class="d-flex flex-wrap gap-3"></div>
										<div class="summary-box border shadow-sm bg-light p-3 rounded-3"
											style="min-width: 300px;">
											<div class="d-flex justify-content-between mb-1 small text-secondary">
												<span>Veroton yhteensä:</span>
												<span id="summa-veroton" class="fw-bold text-dark">0,00 €</span>
											</div>
											<div class="d-flex justify-content-between mb-2 small text-secondary">
												<span>ALV yhteensä:</span>
												<span id="summa-alv" class="fw-bold text-dark">0,00 €</span>
											</div>
											<div class="d-flex justify-content-between border-top pt-2">
												<span class="fw-bold text-dark h6 mb-0">Loppusumma:</span>
												<span id="summa-verollinen" class="fw-bold text-success h5 mb-0">0,00 €</span>
											</div>
										</div>
									</div>
								</div>

								<div class="mt-4 border-top pt-3 text-end">
									<button type="submit"
										class="btn btn-success btn-lg fw-bold px-5 rounded-pill shadow-sm">
										<c:choose><c:when test="${not empty muokattavaTarjous}">💾 Tallenna muutokset</c:when><c:otherwise>💾 Tallenna ja laske tarjous</c:otherwise></c:choose>
									</button>
								</div>
						</form>
					</div>
				</div>

				<!-- REAALIAIKAINEN LASKENTALOGIIKKA JA AUTOMAATTINEN HINNAN PAIVITYS -->
				<script>
					// 1. Hakee valitun tuotteen hinnan rekisteristä ja päivittää sen riville
					function paivitaRivinHinta(selectElement) {
						var valittuOption = selectElement.options[selectElement.selectedIndex];
						var hinta = valittuOption.getAttribute('data-hinta') || 0;
						var rivi = selectElement.closest('tr');
						var hintaInput = rivi.querySelector('input[name="hinta[]"]');
						var yksikkoSelect = rivi.querySelector('select[name="yksikko[]"]');
						if (hintaInput) {
							hintaInput.value = hinta;
						}
						if (yksikkoSelect) {
							yksikkoSelect.value = valittuOption.getAttribute('data-yksikko') || 'KPL';
						}
						laskeYhteissummat();
					}

					// 2. Laskee kaikkien rivien summat reaaliaikaisesti yhteenvetolaatikkoon
					function laskeYhteissummat() {
						var verotonYhteensa = 0;
						var alvYhteensa = 0;
						var yksikkoYhteenvedot = {};
						var rivit = document.querySelectorAll('#rivit-table tbody tr');

						rivit.forEach(function (rivi) {
							var maaraInput = rivi.querySelector('input[name="maara[]"]');
							var hintaInput = rivi.querySelector('input[name="hinta[]"]');
							var alvSelect = rivi.querySelector('select[name="alv[]"]');
							var yksikkoSelect = rivi.querySelector('select[name="yksikko[]"]');

							if (maaraInput && hintaInput && alvSelect && yksikkoSelect) {
								var maara = parseFloat(maaraInput.value) || 0;
								var hinta = parseFloat(hintaInput.value) || 0;
								var alvProsentti = parseFloat(alvSelect.value) || 0;

								var riviVeroton = maara * hinta;
								var riviAlv = riviVeroton * (alvProsentti / 100.0);
								var yksikko = yksikkoSelect.value;

								verotonYhteensa += riviVeroton;
								alvYhteensa += riviAlv;
								if (!yksikkoYhteenvedot[yksikko]) {
									yksikkoYhteenvedot[yksikko] = {
										nimi: yksikkoSelect.options[yksikkoSelect.selectedIndex].text,
										veroton: 0,
										alv: 0
									};
								}
								yksikkoYhteenvedot[yksikko].veroton += riviVeroton;
								yksikkoYhteenvedot[yksikko].alv += riviAlv;
							}
						});

						var verollinenYhteensa = verotonYhteensa + alvYhteensa;
						var yksikkoYhteenvetoElementti = document.getElementById('summa-yksikoittain');
						yksikkoYhteenvetoElementti.innerHTML = '';
						var yksikot = Object.keys(yksikkoYhteenvedot);
						if (yksikot.length > 1) {
							yksikot.forEach(function (yksikko) {
								var summa = yksikkoYhteenvedot[yksikko];
								var kortti = document.createElement('div');
								kortti.className = 'summary-box border shadow-sm bg-light p-3 rounded-3';
								kortti.style.minWidth = '280px';

								var otsikko = document.createElement('div');
								otsikko.className = 'small fw-bold text-secondary mb-2';
								otsikko.textContent = 'Yhteensä: ' + summa.nimi;
								kortti.appendChild(otsikko);

								var verotonRivi = document.createElement('div');
								verotonRivi.className = 'd-flex justify-content-between mb-1 small text-secondary';
								verotonRivi.innerHTML = '<span>Veroton yhteensä:</span><span class="fw-bold text-dark"></span>';
								verotonRivi.lastChild.textContent = summa.veroton.toFixed(2).replace('.', ',') + ' €';
								kortti.appendChild(verotonRivi);

								var alvRivi = document.createElement('div');
								alvRivi.className = 'd-flex justify-content-between mb-2 small text-secondary';
								alvRivi.innerHTML = '<span>ALV yhteensä:</span><span class="fw-bold text-dark"></span>';
								alvRivi.lastChild.textContent = summa.alv.toFixed(2).replace('.', ',') + ' €';
								kortti.appendChild(alvRivi);

								var verollinenRivi = document.createElement('div');
								verollinenRivi.className = 'd-flex justify-content-between border-top pt-2';
								verollinenRivi.innerHTML = '<span class="fw-bold text-dark h6 mb-0">Loppusumma:</span><span class="fw-bold text-success h5 mb-0"></span>';
								verollinenRivi.lastChild.textContent = (summa.veroton + summa.alv)
									.toFixed(2).replace('.', ',') + ' €';
								kortti.appendChild(verollinenRivi);
								yksikkoYhteenvetoElementti.appendChild(kortti);
							});
						}

						// Päivitetään summat käyttöliittymään suomalaisella muotoilulla
						document.getElementById('summa-veroton').innerText = verotonYhteensa
							.toFixed(2).replace('.', ',') + ' €';
						document.getElementById('summa-alv').innerText = alvYhteensa
							.toFixed(2).replace('.', ',') + ' €';
						document.getElementById('summa-verollinen').innerText = verollinenYhteensa
							.toFixed(2).replace('.', ',') + ' €';
					}

					// 3. Lisää uuden tyhjän tuoterivin taulukkoon
					function lisaaRivi() {
						var tBody = document.querySelector('#rivit-table tbody');
						var ensimmainenRivi = tBody.querySelector('tr');
						if (!ensimmainenRivi)
							return;

						// Monistetaan ensimmäinen rivi pohjaksi
						var uusiRivi = ensimmainenRivi.cloneNode(true);

						// Tyhjennetään uuden rivin syötekentät
						var select = uusiRivi.querySelector('select[name="tuote[]"]');
						if (select)
							select.selectedIndex = 0;

						var maara = uusiRivi.querySelector('input[name="maara[]"]');
						if (maara)
							maara.value = "1";

						var hinta = uusiRivi.querySelector('input[name="hinta[]"]');
						if (hinta)
							hinta.value = "";

						var yksikko = uusiRivi.querySelector('select[name="yksikko[]"]');
						if (yksikko)
							yksikko.selectedIndex = 0;

						var alv = uusiRivi.querySelector('select[name="alv[]"]');
						if (alv)
							alv.selectedIndex = 0; // Oletuksena 25.5 %

						tBody.appendChild(uusiRivi);
						laskeYhteissummat();
					}

					// 4. Poistaa valitun tuoterivin taulukosta
					function poistaRivi(painike) {
						var tBody = document.querySelector('#rivit-table tbody');

						// Estetään viimeisen rivin poistaminen
						if (tBody.querySelectorAll('tr').length <= 1) {
							alert('Tarjouksessa täytyy olla vähintään yksi rivi.');
							return;
						}
						var rivi = painike.closest('tr');
						rivi.remove();
						laskeYhteissummat();
					}

					// Ajetaan laskenta kerran käynnistyksen yhteydessä
					document.addEventListener('DOMContentLoaded', function () {
						laskeYhteissummat();
					});
				</script>
			</body>

			</html>