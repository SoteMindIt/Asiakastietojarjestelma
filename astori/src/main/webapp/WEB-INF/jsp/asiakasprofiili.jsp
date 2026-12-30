<%@ page contentType="text/html;charset=UTF-8" language="java" %>
	<%@ taglib prefix="c" uri="jakarta.tags.core" %>
		<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
			<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
				<!DOCTYPE html>
				<html lang="fi">

				<head>
					<meta charset="UTF-8">
					<meta name="viewport" content="width=device-width, initial-scale=1.0">
					<title>Asiakasprofiili - ${asiakas.nimi}</title>
					<link href="${pageContext.request.contextPath}/resources/bootstrap.min.css" rel="stylesheet" />
					<style>
						body {
							background-color: #f8f9fa;
						}

						.rotate-180 {
							transform: rotate(180deg);
						}

						.profile-card {
							background: white;
							border-radius: 8px;
							padding: 25px;
							box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
						}

						.sopimuslomake {
							display: flex;
							flex: 1 1 auto;
							flex-direction: column;
							min-height: 0;
						}

						.sopimuslomake .modal-body {
							min-height: 0;
							overflow-y: auto;
						}

						.col-card {
							background: white;
							border-radius: 8px;
							padding: 20px;
							border: 1px solid #dee2e6;
							box-shadow: 0 1px 3px rgba(0, 0, 0, 0.02);
							height: 100%;
						}

						.disabled-customer-action:disabled {
							opacity: 0.5;
						}
					</style>
				</head>

				<body>

					<!-- YLÄPALKKI -->
					<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4 shadow-sm">
						<div class="container">
							<a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/">Astori</a>
							<div class="navbar-nav me-auto">
								<a class="nav-link active fw-bold"
									href="${pageContext.request.contextPath}/asiakkaat">Asiakkaat</a>
								<a class="nav-link" href="${pageContext.request.contextPath}/yhteistyotahot">Yhteistyötahot</a>
								<a
									class="nav-link" href="${pageContext.request.contextPath}/asetukset">Asetukset</a>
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
						<!-- TAKAISIN-LINKKI -->
						<div class="mb-3">
							<c:url var="asiakaslistanPaluuUrl" value="/asiakkaat">
								<c:param name="page" value="${asiakaslistanPaluusivu}" />
								<c:param name="haku" value="${asiakaslistaHaku}" />
								<c:param name="alue" value="${asiakaslistaAlue}" />
								<c:param name="tila" value="${asiakaslistaTila}" />
								<c:param name="jarjestelma" value="${asiakaslistaJarjestelma}" />
								<c:param name="kotihoito" value="${asiakaslistaKotihoito}" />
								<c:param name="asumispalvelu" value="${asiakaslistaAsumispalvelu}" />
							</c:url>
							<a class="btn btn-link p-0 text-decoration-none"
								href="${asiakaslistanPaluuUrl}">&larr;
								Takaisin asiakaslistaukseen</a>
						</div>
						<c:if test="${not empty viesti}">
							<div class="alert alert-success" role="status"><c:out value="${viesti}" /></div>
						</c:if>
						<c:if test="${not empty virhe}">
							<div class="alert alert-danger" role="alert"><c:out value="${virhe}" /></div>
						</c:if>

						<!-- ASIAKKAAN PROFIILIKORTTI (KATSELU TAI MUOKKAUS) -->
						<div class="profile-card border mb-4 bg-white shadow-sm p-4 rounded-3">

							<!-- ==================== 1. KATSELUTILA (Oletusnäkymä) ==================== -->
							<div id="asiakas-katselu">

								<!-- YLÄRIVI: Nimi vasemmalla, KAIKKI painikkeet oikealla rinnakkain -->
								<div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
									<div>
										<h2 class="fw-bold h4 text-dark mb-1">${asiakas.nimi}</h2>
										<div class="d-flex gap-2 align-items-center flex-wrap">
											<span class="badge bg-secondary">ID #${asiakas.id}</span>
											<c:if test="${asiakas.kotihoitoyritys}">
												<span class="badge bg-info text-dark">Kotihoitoyritys</span>
											</c:if>
											<c:if test="${asiakas.asumispalveluyritys}">
												<span class="badge bg-warning text-dark">Asumispalveluyritys</span>
											</c:if>
											<c:if test="${not empty Myyntiputki_tila}">
												<span
													class="badge bg-primary-subtle text-primary border border-primary-subtle px-2.5 py-1 rounded-2 fw-semibold">
													${Myyntiputki_tila.nayttorivi} </span>
											</c:if>
											<c:if test="${not empty asiakas.yTunnus}">
												<span
													class="badge bg-light text-secondary border px-2.5 py-1 rounded-2">
													Y-tunnus: ${asiakas.yTunnus} </span>
											</c:if>
										</div>
									</div>

									<!-- TOIMINTAPAINIKKEET -->
									<div class="d-flex gap-2 align-items-center flex-wrap">
										<button type="button"
											class="btn btn-sm btn-outline-dark fw-bold py-1.5 px-2.5 small rounded-pill"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#lisaaPalveluyksikkoModal">+
											Palveluyksikkö</button>
										<button type="button"
											class="btn btn-sm btn-outline-success fw-bold py-1.5 px-2.5 small rounded-pill disabled-customer-action"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#lisaaTuoteModal"
											<c:if test="${asiakas.tila != 'AKTIIVINEN'}">disabled
												title="Tuotteita tai palveluja voi lisätä vain aktiiviselle asiakkaalle"</c:if>>+ Tuote/Palvelu</button>
										<button type="button"
											class="btn btn-sm btn-outline-primary py-1.5 px-2.5 small rounded-pill"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#lisaaKirjausModal">+ Lokimerkintä</button>
										<button type="button"
											class="btn btn-sm btn-outline-danger py-1.5 px-2.5 small rounded-pill"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#lisaaTehtavaModal">+ Tehtävä</button>
										<button type="button"
											class="btn btn-sm btn-outline-secondary py-1.5 px-2.5 small rounded-pill"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#lisaaYhModal">+ Yhteyshenkilö</button>
										<button type="button"
											class="btn btn-sm btn-outline-warning fw-bold py-1.5 px-2.5 small rounded-pill"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#lisaaLiiteModal">+ Liitetiedosto</button>
										<button type="button"
											class="btn btn-sm btn-outline-info fw-bold py-1.5 px-2.5 small rounded-pill disabled-customer-action"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#lisaaSopimusModal"
											<c:if test="${asiakas.tila != 'AKTIIVINEN'}">disabled
												title="Sopimuksen voi luoda vain aktiiviselle asiakkaalle"</c:if>>+ Sopimus</button>
										<button type="button"
											class="btn btn-sm btn-primary fw-bold py-1.5 px-3 shadow-sm rounded-pill ms-md-2"
											style="font-size: 0.85em;" data-bs-toggle="modal"
											data-bs-target="#muokkaaAsiakasModal">✏️ Muokkaa</button>

										<!-- ❌ ASIAKKAAN POISTAMINEN (Varmistuksella varustettu roskakori) -->
										<form action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/poista"
											method="post" class="d-inline m-0"
											onsubmit="return confirm('⚠️ VAROITUS: Haluatko varmasti poistaa asiakkaan \'${asiakas.nimi}\' ja KAIKKI siihen liittyvät kirjaukset, palveluyksiköt ja sopimukset? Tätä toimintoa ei voi perua!')">
											<button type="submit"
												class="btn btn-sm btn-outline-danger fw-bold py-1.5 px-3 rounded-pill"
												style="font-size: 0.85em;">❌ Poista asiakkuus</button>
										</form>
									</div>

								</div>

								<!-- PERUSTIEDOT KAKSISARAKKEISENA -->
								<div class="row g-4 mb-4">
									<!-- Vasen sarake: Yrityksen omat perustiedot -->
									<div class="col-md-6">
										<div class="pe-md-3">
											<p class="mb-2">
												<strong>📞 Puhelinnumero:</strong> ${not empty asiakas.puhelin ?
												asiakas.puhelin : '<span class="text-muted italic">Ei
													määritelty</span>'}
											</p>
											<p class="mb-2">
												<strong>✉️ Sähköposti:</strong> ${not empty asiakas.sahkoposti ?
												asiakas.sahkoposti : '<span class="text-muted italic">Ei
													määritelty</span>'}
											</p>
											<p class="mb-2">
												<strong>Käytössä oleva potilastietojärjestelmä:</strong>
												<c:forEach var="jarjestelma" items="${asiakas.potilastietojarjestelmat}"
													varStatus="status">
													<c:if test="${!status.first}">, </c:if>${jarjestelma.nimi}
												</c:forEach>
											</p>
											<p class="mb-2">
												<strong>🌐 Kotisivu:</strong>
												<c:choose>
													<c:when test="${not empty asiakas.kotisivu}">
														<a href="${asiakas.kotisivu}" target="_blank"
															class="text-primary text-decoration-none fw-bold">${asiakas.kotisivu}</a>
													</c:when>
													<c:otherwise>
														<span class="text-muted italic">Ei määritelty</span>
													</c:otherwise>
												</c:choose>
											</p>
											<p class="mb-2">
												<strong>📍 Katuosoite:</strong> ${not empty asiakas.katuosoite ?
												asiakas.katuosoite : '<span class="text-muted italic">Ei
													määritelty</span>'}
											</p>
											<p class="mb-2">
												<strong>📮 Postitoimipaikka:</strong> ${not empty
												asiakas.postitoimipaikka ? asiakas.postinumero += ' ' +=
												asiakas.postitoimipaikka : '<span class="text-muted italic">Ei
													määritelty</span>'}
											</p>
											<p class="mb-0">
												<strong>🏢 Hyvinvointialueet:</strong>
												<c:choose>
													<c:when test="${not empty asiakas.hyvinvointialueet}">
														<c:forEach var="asiakasAlue" items="${asiakas.hyvinvointialueet}" varStatus="alueTila">
															<c:if test="${alueTila.index > 0}">, </c:if>
															<c:out value="${asiakasAlue.nimi}" />
														</c:forEach>
													</c:when>
													<c:otherwise><span class="text-muted italic">Ei määritelty</span></c:otherwise>
												</c:choose>
											</p>
										</div>
									</div>

									<!-- Oikea sarake: Asiakkaan yleinen pääyhteyshenkilö -->
									<div class="col-md-6">
										<div
											class="p-3 bg-light rounded-3 border h-100 d-flex flex-column justify-content-center">
											<h6 class="fw-bold text-uppercase text-secondary mb-2"
												style="font-size: 0.75em; letter-spacing: 0.5px;">👥
												Organisaation pääyhteyshenkilö</h6>

											<c:set var="paayhteyshenkiloLoytyi" value="false" />
											<c:if test="${not empty organisaationPaayhteyshenkilo}">
												<div class="text-dark">
													<div class="fw-bold h6 mb-0">${organisaationPaayhteyshenkilo.nimi}</div>
													<div class="text-muted small mb-2">${organisaationPaayhteyshenkilo.rooli}</div>
													<div class="small">
														<div class="mb-1">✉️ ${organisaationPaayhteyshenkilo.sahkoposti}</div>
														<div>📞 ${organisaationPaayhteyshenkilo.puhelin}</div>
													</div>
												</div>
												<c:set var="paayhteyshenkiloLoytyi" value="true" />
											</c:if>

											<c:if test="${!paayhteyshenkiloLoytyi}">
												<div class="text-muted italic small text-center py-2">
													Ei määriteltyä yleistä pääyhteyshenkilöä.<br> Voit lisätä
													sellaisen yläpuolelta.
												</div>
											</c:if>
										</div>
									</div>
								</div>
							</div>
							<!-- /asiakas-katselu -->
							<c:if test="${not empty asiakas.kuvaus}">
								<div class="mb-4 p-3 bg-white rounded-3 border">
									<h6 class="fw-bold text-uppercase text-secondary mb-2"
										style="font-size: 0.75em; letter-spacing: 0.5px;">📝
										Asiakkaan kuvaus ja sisäiset huomiot</h6>
									<div class="text-dark small" style="white-space: pre-line; line-height: 1.5;">
										${asiakas.kuvaus}</div>
								</div>
							</c:if>



							<!-- 💡 LOKI JA MUISTIINPANOT (Kokoontaitettava versio nuoli-indikaattorilla) -->
							<div class="mb-4">
								<div class="border bg-white p-3 rounded-3">

									<!-- Klikattava otsikkorivi, joka toimii haitarin kytkimenä -->
									<div class="d-flex justify-content-between align-items-center"
										style="cursor: pointer;" data-bs-toggle="collapse"
										data-bs-target="#lokiKirjauksetCollapse" aria-expanded="false"
										aria-controls="lokiKirjauksetCollapse"
										onclick="this.querySelector('.accordion-nuoli-loki').classList.toggle('rotate-180')">

										<h6 class="fw-bold text-uppercase text-secondary mb-0"
											style="letter-spacing: 0.5px; font-size: 0.75em;">📋
											Asiakkaan loki ja muistiinpanot (${kirjaukset.size()})</h6>

										<!-- Dynaaminen nuolikuvake, joka kääntyy -->
										<span class="accordion-nuoli-loki text-muted fw-bold"
											style="transition: transform 0.2s ease; display: inline-block;">
											▼ </span>
									</div>

									<!-- TÄMÄ LOKISISÄLTÖ ON OLETUSARVOISESTI PIILOSSA (Aukeaa klikkaamalla otsikkoa) -->
									<div class="collapse mt-3" id="lokiKirjauksetCollapse">
										<div class="bg-light rounded-3 border p-3"
											style="max-height: 300px; overflow-y: auto;">

											<c:forEach var="k" items="${kirjaukset}">
												<div
													class="p-2 border-bottom mb-2 text-dark small position-relative bg-white rounded shadow-sm">
													<div class="d-flex justify-content-between align-items-center mb-1">

														<!-- Aikaleima & Dynaaminen Kirjaustyyppi rinnakkain -->
														<div class="d-flex align-items-center gap-2">
															<!-- Tapahtumapäivä suomalaisessa muodossa -->
															<small class="text-muted fw-semibold">
																<c:set var="lokiAika"
																	value="${k.luontiaika.toString().substring(0, 10)}" />
																<fmt:parseDate value="${lokiAika}"
																	pattern="yyyy-MM-dd" var="parsituLoki" type="date" />
																<fmt:formatDate value="${parsituLoki}"
																	pattern="dd.MM.yyyy" />
															</small>

															<!-- 🔌 UUSI: Näytetään dynaaminen luokitus-badge väreineen, jos se on kytketty -->
															<c:choose>
																<c:when test="${k.kirjaustyyppi != null}">
																	<span
																		class="badge text-white fw-bold px-2 py-0.5 rounded-pill"
																		style="background-color: ${k.kirjaustyyppi.vari}; font-size: 0.75rem;">
																		${k.kirjaustyyppi.nimi}
																	</span>
																</c:when>
																<c:otherwise>
																	<span class="badge bg-secondary fw-bold px-2 py-0.5 rounded-pill"
																		style="font-size: 0.75rem;">Kirjaustyyppi poistettu</span>
																</c:otherwise>
															</c:choose>
														</div>

														<!-- Painikkeet: Muokkaa ja arkistoiva Poista rinnakkain -->
														<div class="d-flex gap-2">
															<!-- 🔌 KORJAUS: Lisätty data-kirjaustyyppi-id muokkausta varten -->
															<button type="button"
																class="btn btn-sm btn-link text-primary py-0 px-1 text-decoration-none muokkaa-loki-btn"
																style="font-size: 0.85em;" data-id="${k.id}"
																data-teksti="<c:out value='${k.teksti}'/>"
																data-paivamaara="${k.luontiaika.toString().substring(0, 10)}"
																data-kirjaustyyppi-id="${k.kirjaustyyppi != null ? k.kirjaustyyppi.id : ''}"
																data-linkki="${not empty k.linkitetytKirjaukset ? k.linkitetytKirjaukset[0].id : ''}">
																Muokkaa</button>

															<form
																action="${pageContext.request.contextPath}/kirjaus/poista/${k.id}"
																method="post" class="d-inline"
																onsubmit="return confirm('Haluatko varmasti poistaa tämän lokimerkinnän? Merkintä arkistoidaan järjestelmälokiin.')">
																<input type="hidden" name="asiakasId"
																	value="${asiakas.id}">
																<button type="submit"
																	class="btn btn-sm btn-link text-danger py-0 px-1 text-decoration-none"
																	style="font-size: 0.85em; font-weight: 500;">
																	Poista</button>
															</form>
														</div>
													</div>
													<div
														style="white-space: pre-line; line-height: 1.4; margin-bottom: 8px;">
														${k.teksti}</div>

													<!-- 🔗 JIRA-TYYLINEN LINKITETTYJEN MERKINTÖJEN HAITARILISTA -->
													<c:if test="${not empty k.linkitetytKirjaukset}">
														<div class="accordion mt-2 mb-1" id="accordionParent-${k.id}">
															<div class="accordion-item border-0 bg-transparent">
																<h2 class="accordion-header" id="heading-${k.id}">
																	<button
																		class="accordion-button collapsed py-1 px-2 bg-light text-secondary fw-semibold border rounded"
																		type="button" data-bs-toggle="collapse"
																		data-bs-target="#collapseLinks-${k.id}"
																		aria-expanded="false"
																		aria-controls="collapseLinks-${k.id}"
																		style="font-size: 0.75rem !important; box-shadow: none; padding-top: 2px !important; padding-bottom: 2px !important;">
																		<span
																			style="font-size: 1.0em; margin-right: 4px;">🔗</span>
																		Linkitykset muihin kirjauksiin
																		(${k.linkitetytKirjaukset.size()})
																	</button>
																</h2>
																<div id="collapseLinks-${k.id}"
																	class="accordion-collapse collapse"
																	aria-labelledby="heading-${k.id}"
																	data-bs-parent="#accordionParent-${k.id}">
																	<div
																		class="accordion-body p-2 bg-white border border-top-0 rounded-bottom">
																		<div class="d-flex flex-column gap-1">
																			<c:forEach items="${k.linkitetytKirjaukset}"
																				var="linkitetty">
																				<div class="p-1 rounded bg-light border-start border-secondary border-3 d-flex justify-content-between align-items-center"
																					style="font-size: 0.9em;">
																					<div
																						style="max-width: 70%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">
																						<strong
																							class="text-primary">${linkitetty.asiakas.nimi}:</strong>
																						<span class="text-dark">
																							<c:out
																								value="${linkitetty.teksti}" />
																						</span>
																					</div>
																					<div
																						class="d-flex gap-1 align-items-center">
																						<!-- Avaa-nappi profiiliin siirtymistä varten -->
																						<a href="${pageContext.request.contextPath}/asiakas/${linkitetty.asiakas.id}"
																							class="btn btn-xs btn-outline-primary py-0 px-1 text-decoration-none fw-bold"
																							style="font-size: 0.8em; white-space: nowrap;"
																							title="Siirry asiakkaan profiiliin">
																							Avaa → </a>

																						<!-- 🗑️ UUSI: Roskakorinappi linkityksen poistamiseen -->
																						<form
																							action="${pageContext.request.contextPath}/kirjaus/${k.id}/poista-linkki/${linkitetty.id}"
																							method="post"
																							class="d-inline m-0"
																							onsubmit="return confirm('Haluatko varmasti poistaa tämän sopimuslinkityksen näiden kahden asiakkaan väliltä?')">
																							<input type="hidden"
																								name="asiakasId"
																								value="${asiakas.id}">
																							<button type="submit"
																								class="btn btn-xs btn-link text-danger py-0 px-1 text-decoration-none fw-bold"
																								style="font-size: 0.8em; line-height: 1;"
																								title="Poista linkitys">
																								<i
																									class="bi bi-trash"></i>
																								Poista
																							</button>
																						</form>
																					</div>
																				</div>
																			</c:forEach>
																		</div>

																	</div>
																</div>
															</div>
														</div>
													</c:if>

												</div>
											</c:forEach>

											<!-- Jos kirjauksia ei ole ollenkaan -->
											<c:if test="${empty kirjaukset}">
												<div class="text-center py-4 text-muted italic small">
													Asiakkaalle ei ole vielä tehty lokimerkintöjä. Voit lisätä
													ensimmäisen yläpuolelta.</div>
											</c:if>

										</div>
									</div>
									<!-- /collapse -->

								</div>
							</div>


							<!-- ASIAKASKOHTAISET TEHTÄVÄT -->
							<c:if test="${not empty tehtavat}">
							<div class="mb-4">
								<div class="border bg-white p-3 rounded-3">
									<div class="d-flex justify-content-between align-items-center"
										style="cursor: pointer;" data-bs-toggle="collapse"
										data-bs-target="#tehtavatCollapse" aria-expanded="false"
										aria-controls="tehtavatCollapse"
										onclick="this.querySelector('.accordion-nuoli-tehtava').classList.toggle('rotate-180')">
										<h6 class="fw-bold text-uppercase text-secondary mb-0"
											style="letter-spacing: 0.5px; font-size: 0.75em;">✓
											Asiakkaan tehtävät (${tehtavat.size()})</h6>
										<span class="accordion-nuoli-tehtava text-muted fw-bold"
											style="transition: transform 0.2s ease; display: inline-block;">▼</span>
									</div>

									<div class="collapse mt-3" id="tehtavatCollapse">
										<div class="bg-light rounded-3 border p-3"
											style="max-height: 420px; overflow-y: auto;">
											<c:choose>
												<c:when test="${not empty tehtavat}">
													<c:forEach var="tehtava" items="${tehtavat}">
														<div class="p-3 border mb-2 bg-white rounded shadow-sm">
															<div class="d-flex justify-content-between align-items-start gap-3">
																<div class="flex-grow-1">
																	<div class="d-flex align-items-center gap-2 mb-1">
																		<strong class="${tehtava.valmis ? 'text-decoration-line-through text-muted' : 'text-dark'}">
																			<c:out value="${tehtava.otsikko}" />
																		</strong>
																		<c:choose>
																			<c:when test="${tehtava.valmis}">
																				<span class="badge bg-success">Valmis</span>
																			</c:when>
																			<c:otherwise>
																				<span class="badge bg-warning text-dark">Kesken</span>
																			</c:otherwise>
																		</c:choose>
																	</div>
																	<div class="small text-secondary mb-2" style="white-space: pre-line;">
																		<c:out value="${tehtava.kuvaus}" />
																	</div>
																	<div class="small text-muted">
																		Luotu ${tehtava.luontipaivamaara}
																		<c:if test="${tehtava.valmis && tehtava.valmistumispaivamaara != null}">
																			&nbsp;|&nbsp; Valmistui ${tehtava.valmistumispaivamaara}
																		</c:if>
																	</div>
																</div>
																<div class="text-end" style="min-width: 150px;">
																	<div class="small fw-bold ${tehtava.valmis ? 'text-success' : 'text-danger'}">
																		Määräpäivä ${tehtava.maarapaiva}
																	</div>
																	<div class="d-flex justify-content-end gap-1 mt-2">
																		<form action="${pageContext.request.contextPath}/tehtava/${tehtava.id}/valmis"
																			method="post" class="d-inline">
																			<input type="hidden" name="asiakasId" value="${asiakas.id}">
																			<input type="hidden" name="valmis" value="${!tehtava.valmis}">
																			<button type="submit"
																				class="btn btn-sm ${tehtava.valmis ? 'btn-outline-secondary' : 'btn-outline-success'} py-0 px-2">
																				${tehtava.valmis ? 'Palauta kesken' : 'Merkitse valmiiksi'}
																			</button>
																		</form>
																		<button type="button"
																			class="btn btn-sm btn-link text-primary py-0 px-1 text-decoration-none muokkaa-tehtava-btn"
																			data-id="${tehtava.id}"
																			data-otsikko="<c:out value='${tehtava.otsikko}'/>"
																			data-kuvaus="<c:out value='${tehtava.kuvaus}'/>"
																			data-luonti="${tehtava.luontipaivamaara}"
																			data-maarapaiva="${tehtava.maarapaiva}">
																			Muokkaa
																		</button>
																		<form action="${pageContext.request.contextPath}/tehtava/${tehtava.id}/poista"
																			method="post" class="d-inline"
																			onsubmit="return confirm('Haluatko varmasti poistaa tämän tehtävän?')">
																			<input type="hidden" name="asiakasId" value="${asiakas.id}">
																			<button type="submit"
																				class="btn btn-sm btn-link text-danger py-0 px-1 text-decoration-none">
																				Poista
																			</button>
																		</form>
																	</div>
																</div>
															</div>
														</div>
													</c:forEach>
												</c:when>
												<c:otherwise>
													<div class="text-center py-4 text-muted small">
														Asiakkaalle ei ole vielä tehtäviä. Lisää ensimmäinen tehtävä yläpuolelta.
													</div>
												</c:otherwise>
											</c:choose>
										</div>
									</div>
								</div>
							</div>
							</c:if>


							<!-- TÄYSLEVEÄT KORTIT ALLEKKAIN (Korjaa tyhjät aukot sivuilla) -->
							<c:if test="${not empty asiakas.palveluyksikot}">
							<div class="row g-4 mb-4">

								<!-- KORTTI: PALVELUYKSIKÖT (Kokoontaitettava versio nuoli-indikaattorilla) -->
								<div class="col-12">
									<div class="border bg-white p-3 rounded-3">

										<!-- Klikattava otsikkorivi, joka toimii kytkimenä -->
										<div class="d-flex justify-content-between align-items-center"
											style="cursor: pointer;" data-bs-toggle="collapse"
											data-bs-target="#palveluyksikotCollapse" aria-expanded="false"
											aria-controls="palveluyksikotCollapse"
											onclick="this.querySelector('.accordion-nuoli').classList.toggle('rotate-180')">

											<h3 class="fw-bold h6 text-secondary text-uppercase mb-0"
												style="letter-spacing: 0.5px;">🏢 Palveluyksiköt ja
												toimipisteet (${asiakas.palveluyksikot.size()})</h3>

											<!-- Dynaaminen nuolikuvake, joka kääntyy -->
											<span class="accordion-nuoli text-muted fw-bold"
												style="transition: transform 0.2s ease; display: inline-block;">
												▼ </span>
										</div>

										<div class="collapse mt-3" id="palveluyksikotCollapse">
											<c:choose>
												<c:when test="${not empty asiakas.palveluyksikot}">
													<div class="d-flex flex-wrap gap-3">
														<c:forEach var="yksikko" items="${asiakas.palveluyksikot}">
															<div class="card p-3 shadow-sm border bg-light d-flex flex-column justify-content-between"
																style="min-width: 300px; flex: 1 1 30%;">
																<div>
																	<div
																		class="d-flex justify-content-between align-items-start mb-2">
																		<div>
																			<strong
																				class="text-dark h6 mb-0 d-block">${yksikko.nimi}</strong>
																			<c:if
																				test="${not empty yksikko.hyvinvointialue}">
																				<span
																					class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill mt-1"
																					style="font-size: 0.75em;">
																					${yksikko.hyvinvointialue.nimi}
																				</span>
																			</c:if>
																		</div>
																		<button type="button"
																			class="btn btn-sm btn-outline-primary py-0 px-2 muokkaa-py-btn"
																			style="font-size: 0.8em;"
																			data-id="${yksikko.id}"
																			data-nimi="${yksikko.nimi}"
																			data-alue="${yksikko.hyvinvointialue}"
																			data-katu="${yksikko.katuosoite}"
																			data-pno="${yksikko.postinumero}"
																			data-ptp="${yksikko.postitoimipaikka}"
																			data-puh="${yksikko.puhelin}"
																			data-email="${yksikko.sahkoposti}"
																			data-kuvaus="<c:out value='${yksikko.kuvaus}'/>">
																			Muokkaa</button>
																	</div>

																	<!-- Osoite- ja yhteystiedot -->
																	<div class="text-muted small mt-2">
																		<c:if test="${not empty yksikko.katuosoite}">
																			<div class="mb-1">📍 ${yksikko.katuosoite},
																				${yksikko.postinumero}
																				${yksikko.postitoimipaikka}</div>
																		</c:if>
																		<c:if test="${not empty yksikko.puhelin}">
																			<div class="mb-1">📞 ${yksikko.puhelin}
																			</div>
																		</c:if>
																		<c:if test="${not empty yksikko.sahkoposti}">
																			<div class="mb-1">✉️ ${yksikko.sahkoposti}
																			</div>
																		</c:if>
																	</div>

																	<!-- Yksikön omat yhteyshenkilöt -->
																	<div class="mt-3 pt-2 border-top">
																		<h6 class="fw-bold text-uppercase text-secondary mb-2"
																			style="font-size: 0.7em; letter-spacing: 0.5px;">
																			Yksikön vastuuhenkilöt</h6>
																		<c:forEach var="yh"
																			items="${yksikko.yhteyshenkilot}">
																			<div
																				class="p-2 bg-white rounded border shadow-sm mb-1 text-dark small">
																				<div
																					class="d-flex justify-content-between align-items-center">
																					<strong>👤 ${yh.nimi}</strong> <span
																						class="text-muted"
																						style="font-size: 0.85em;">${yh.rooli}</span>
																				</div>
																				<div class="text-muted"
																					style="font-size: 0.85em; margin-left: 18px;">
																					<span class="me-2">✉️
																						${yh.sahkoposti}</span> <span>📞
																						${yh.puhelin}</span>
																				</div>
																			</div>
																		</c:forEach>
																		<c:if test="${empty yksikko.yhteyshenkilot}">
																			<div
																				class="text-muted italic small text-center py-1">
																				Ei nimettyjä omia vastuuhenkilöitä.
																			</div>
																		</c:if>
																	</div>

																	<!-- Lyhyt kuvausteksti -->
																	<c:if test="${not empty yksikko.kuvaus}">
																		<div class="mt-2 p-2 bg-white rounded border small text-secondary"
																			style="font-size: 0.85em; white-space: pre-line;">
																			${yksikko.kuvaus}</div>
																	</c:if>
																</div>
															</div>
														</c:forEach>
													</div>
												</c:when>
												<c:otherwise>
													<div
														class="p-3 bg-light rounded text-center text-muted small italic">
														Asiakkaalle ei ole vielä luotu erillisiä palveluyksiköitä.
														Voit lisätä ensimmäisen yksikön yläpuolelta.</div>
												</c:otherwise>
											</c:choose>
										</div>

									</div>
								</div>
							</div>
							<!-- /row g-4 mb-4 palveluyksiköt -->
							</c:if>
							<!-- KORTTI: YHTEYSHENKILÖT (Kokoontaitettava versio nuoli-indikaattorilla) -->
							<c:if test="${not empty yhteyshenkilot}">
							<div class="row g-4 mb-4">
								<div class="col-12">
									<div class="border bg-white p-3 rounded-3">

										<!-- Klikattava otsikkorivi, joka toimii kytkimenä -->
										<div class="d-flex justify-content-between align-items-center"
											style="cursor: pointer;" data-bs-toggle="collapse"
											data-bs-target="#yhteyshenkilotCollapse" aria-expanded="false"
											aria-controls="yhteyshenkilotCollapse"
											onclick="this.querySelector('.accordion-nuoli-yh').classList.toggle('rotate-180')">

											<h3 class="fw-bold h6 text-secondary text-uppercase mb-0"
												style="letter-spacing: 0.5px;">👥 Kaikki yhteyshenkilöt
												(${yhteyshenkilot.size()})</h3>

											<!-- Dynaaminen nuolikuvake, joka kääntyy -->
											<span class="accordion-nuoli-yh text-muted fw-bold"
												style="transition: transform 0.2s ease; display: inline-block;">
												▼ </span>
										</div>

										<!-- TÄMÄ OSIO ON OLETUSARVOISESTI PIILOSSA (Aukeaa klikkaamalla) -->
										<div class="collapse mt-3" id="yhteyshenkilotCollapse">
											<c:choose>
												<c:when test="${not empty yhteyshenkilot}">
													<div class="d-flex flex-wrap gap-3">
														<c:forEach var="h" items="${yhteyshenkilot}">
															<div class="card p-3 shadow-sm border bg-light d-flex flex-row justify-content-between align-items-center"
																style="min-width: 280px; flex: 1 1 30%;">
																<div>
																	<div
																		class="d-flex align-items-center gap-2 flex-wrap">
																		<strong
																			class="text-dark small d-block">${h.nimi}</strong>

																		<c:if
																			test="${organisaationPaayhteyshenkilo != null && h.id == organisaationPaayhteyshenkilo.id}">
																			<span
																				class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill"
																				style="font-size: 0.7em;">Pääyhteyshenkilö</span>
																		</c:if>

																		<!-- Jos henkilö kuuluu tiettyyn palveluyksikköön, näytetään siitä siisti badge -->
																		<c:if test="${not empty h.palveluyksikko}">
																			<span
																				class="badge bg-secondary-subtle text-secondary border border-secondary-subtle rounded-pill"
																				style="font-size: 0.7em;"> 🏢
																				${h.palveluyksikko.nimi} </span>
																		</c:if>
																	</div>
																	<span class="text-muted d-block"
																		style="font-size: 0.8em;">${h.rooli}</span>
																	<div class="text-muted mt-2"
																		style="font-size: 0.75em;">
																		<div class="mb-1">✉️ ${h.sahkoposti}</div>
																		<div>📞 ${h.puhelin}</div>
																	</div>
																</div>
																<div class="d-flex gap-2">
																	<button type="button"
																		class="btn btn-sm btn-outline-primary py-1 px-2 muokkaa-yh-btn"
																		data-id="${h.id}" data-nimi="${h.nimi}"
																		data-rooli="${h.rooli}" data-email="${h.sahkoposti}"
																		data-puh="${h.puhelin}"
																		data-palveluyksikko-id="${h.palveluyksikko != null ? h.palveluyksikko.id : ''}"
																		data-organisaation-paayhteyshenkilo="${organisaationPaayhteyshenkilo != null && h.id == organisaationPaayhteyshenkilo.id}"
																		style="font-size: 0.8em;">Muokkaa</button>
																	<form action="${pageContext.request.contextPath}/yhteyshenkilo/${h.id}/poista"
																		method="post" class="d-inline"
																		onsubmit="return confirm('Haluatko varmasti poistaa yhteyshenkilön?');">
																		<button type="submit"
																			class="btn btn-sm btn-outline-danger py-1 px-2"
																			style="font-size: 0.8em;">Poista</button>
																	</form>
																</div>
															</div>
														</c:forEach>
													</div>
												</c:when>
												<c:otherwise>
													<div
														class="p-3 bg-light rounded text-center text-muted small italic">
														Asiakkaalle ei ole vielä luotu yhteyshenkilöitä. Voit lisätä
														ensimmäisen yläpuolelta.</div>
												</c:otherwise>
											</c:choose>
										</div>

									</div>
								</div>
							</div>
							<!-- /yhteyshenkilöt -->
							</c:if>


							<!-- KORTTI: MYYDYT PALVELUT -->
							<c:if test="${not empty ostetutTuotteet}">
							<div class="row g-4 mb-4">
								<div class="col-12">
									<div class="border bg-white p-3 rounded-3">
										<div class="d-flex justify-content-between align-items-center mb-3">
											<h3 class="fw-bold h6 text-secondary text-uppercase mb-0"
												style="letter-spacing: 0.5px;">🛒 Ostetut tuotteet ja
												palvelut</h3>
											<c:if test="${not empty ostetutTuotteet}">
												<!-- Ryhmitetään badget allekkain oikeaan reunaan -->
												<div class="d-flex flex-column align-items-end gap-2">

													<!-- 1. Verollinen kokonaisarvo -->
													<span
														class="badge bg-success-subtle text-success border border-success-subtle fw-bold px-3 py-1.5 rounded-2">
														Asiakkuuden kokonaisarvo (sis. ALV):
														<c:set var="yhteissummaVerollinen" value="0" />
														<c:forEach var="ot" items="${ostetutTuotteet}">
															<c:set var="yhteissummaVerollinen"
																value="${yhteissummaVerollinen + ot.verollinenKokonaishinta}" />
														</c:forEach>
														<fmt:formatNumber value="${yhteissummaVerollinen}"
															type="currency" currencySymbol="€" />
													</span>

													<!-- 2. Veroton myynti yhteensä -->
													<span
														class="badge bg-secondary-subtle text-secondary border border-secondary-subtle fw-bold px-3 py-1.5 rounded-2">
														Veroton myynti yhteensä (Alv 0%):
														<c:set var="yhteissummaVeroton" value="0" />
														<c:forEach var="ot" items="${ostetutTuotteet}">
															<c:set var="yhteissummaVeroton"
																value="${yhteissummaVeroton + ot.kokonaishinta}" />
														</c:forEach>
														<fmt:formatNumber value="${yhteissummaVeroton}" type="currency"
															currencySymbol="€" />
													</span>

												</div>
											</c:if>
										</div>

										<c:choose>
											<c:when test="${not empty ostetutTuotteet}">
												<div class="table-responsive">
													<table class="table table-sm table-hover mb-0 align-middle small">
														<thead class="table-light text-secondary">
															<tr>
																<th>Tuote / Palvelu</th>
																<th>Määrä</th>
																<th>Yksikköhinta (Alv 0%)</th>
																<th>Ostopäivä</th>
																<th class="text-end">Yhteensä (Alv 0%)</th>
																<th class="text-end">ALV-kanta</th>
																<th class="text-end">Yhteensä (Verollinen)</th>
																<th class="text-end">Toiminnot</th>
															</tr>
														</thead>
														<tbody>
															<c:forEach var="ot" items="${ostetutTuotteet}">
																<tr>
																	<td><span
																			class="fw-bold text-dark">${ot.tuote.nimi}</span>
																	</td>
																	<td>${ot.maara}${ot.tuote.yksikko.lyhenne}</td>
																	<td>
																		<fmt:formatNumber value="${ot.myyntihinta}"
																			type="currency" currencySymbol="€" />
																	</td>
																	<td>
																		<fmt:parseDate value="${ot.ostopaivamaara}"
																			pattern="yyyy-MM-dd" var="parsedOstoPvm"
																			type="date" />
																		<fmt:formatDate value="${parsedOstoPvm}"
																			pattern="dd.MM.yyyy" />
																	</td>

																	<td class="text-end text-secondary">
																		<fmt:formatNumber value="${ot.kokonaishinta}"
																			type="currency" currencySymbol="€" />
																	</td>

																	<td class="text-end text-muted">
																		<fmt:formatNumber
																			value="${ot.alvKanta.prosentti}"
																			maxFractionDigits="1" />
																		%
																	</td>

																	<td class="text-end fw-bold text-dark">
																		<fmt:formatNumber
																			value="${ot.verollinenKokonaishinta}"
																			type="currency" currencySymbol="€" />
																	</td>

																	<td class="text-end">
																		<button type="button"
																			class="btn btn-sm btn-outline-primary rounded-pill px-3 muokkaa-palvelu-painike"
																			data-bs-toggle="modal"
																			data-bs-target="#keskitettyMuokkaaPalveluModal"
																			data-id="${ot.id}"
																			data-tuote="${ot.tuote.nimi}"
																			data-maara="${ot.maara}"
																			data-hinta="${ot.myyntihinta}"
																			data-pvm="${ot.ostopaivamaara}">Muokkaa</button>
																		<button type="button"
																			class="btn btn-sm btn-outline-danger rounded-pill px-3 avaapoistomodal"
																			data-bs-toggle="modal"
																			data-bs-target="#varmistaPoistoModal"
																			data-id="${ot.id}"
																			data-tuote="${ot.tuote.nimi}">Poista</button>
																	</td>
																</tr>
															</c:forEach>
														</tbody>
													</table>
												</div>
											</c:when>
											<c:otherwise>
												<div class="p-3 bg-light rounded text-center text-muted small italic">
													Ei kirjattuja hankintoja. Voit kirjata uuden hankinnan
													yläpuolelta.</div>
											</c:otherwise>
										</c:choose>
									</div>
								</div>
							</div>
							<!-- /ostetut tuotteet -->
							</c:if>


							<!-- LISTAUS ASIAKKAAN AIEMMISTA TARJOUKSISTA -->
							<div class="row g-4 mb-4">
								<div class="col-12">
									<div class="border bg-white p-3 rounded-3">
										<!-- 💡 KORJATTU: Otsikko ja uusi dynaaminen tarjouspainike rinnakkain -->
										<div class="d-flex justify-content-between align-items-center mb-3">
											<h3 class="fw-bold h5 text-dark mb-0">📜 Tallennetut
												tarjoukset (${tarjouksetMaara})</h3>
											<div class="d-flex gap-2">
												<a href="${pageContext.request.contextPath}/asiakas/${asiakas.id}/tarjoukset"
													class="btn btn-sm btn-success fw-bold py-1.5 px-3 rounded-pill shadow-sm">
													➕ Luo uusi tarjouslaskelma</a>
												<a href="${pageContext.request.contextPath}/asiakas/${asiakas.id}/tarjoukset#aiemmat-tarjoukset"
													class="btn btn-sm btn-success fw-bold py-1.5 px-3 rounded-pill shadow-sm">
													✏️ Muokkaa tarjouslaskelmia</a>
											</div>
										</div>

										<div class="table-responsive">
											<table class="table table-sm table-hover mb-0 align-middle">
												<thead class="table-light">
													<tr>
														<th>Tarjousnumero</th>
														<th>Päivämäärä</th>
														<th>Voimassaolo</th>
														<th>Hyväksytty</th>
														<th class="text-end">Summa (Verollinen)</th>
														<th class="text-end">Toiminnot</th>
													</tr>
												</thead>
												<tbody>
													<c:forEach var="t" items="${tarjoukset}">
														<tr>
															<td><strong>${t.tarjousNumero}</strong></td>
															<td>${t.pvm}</td>
															<td>${t.voimassaoloPvm}</td>
															<td>
																<c:choose>
																	<c:when test="${t.hyvaksytty}">Kyllä</c:when>
																	<c:otherwise>Ei</c:otherwise>
																</c:choose>
															</td>
															<td class="text-end fw-bold text-success">
																${t.verollinenYhteensa} €</td>
															<td class="text-end"><a
																	href="${pageContext.request.contextPath}/tarjous/${t.id}/lataa-pdf"
																	class="btn btn-sm btn-outline-secondary px-2">Lataa
																	PDF</a></td>
														</tr>
													</c:forEach>
													<c:if test="${empty tarjoukset}">
														<tr>
															<td colspan="6" class="text-center text-muted py-3">Ei
																tallennettuja tarjouksia.</td>
														</tr>
													</c:if>
												</tbody>
											</table>
										</div>
									</div>
								</div>
							</div>
							<!-- /tarjoukset -->

							<!-- ASIAKKAAN LIITETIEDOSTOT -->
							<c:if test="${not empty asiakasliitteet}">
							<div class="row g-4 mb-4">
								<div class="col-12">
									<div class="border bg-white p-3 rounded-3">
										<h3 class="fw-bold h5 text-dark mb-3">Liitetiedostot (${asiakasliitteet.size()})</h3>
										<c:choose>
											<c:when test="${not empty asiakasliitteet}">
												<div class="table-responsive">
													<table class="table table-sm table-hover mb-0 align-middle">
														<thead class="table-light">
															<tr>
																<th>Tiedosto</th>
																<th>Selite</th>
																<th>Lisätty</th>
																<th class="text-end">Toiminnot</th>
															</tr>
														</thead>
														<tbody>
															<c:forEach var="liite" items="${asiakasliitteet}">
																<tr>
																	<td><c:out value="${liite.tiedostonNimi}" /></td>
																	<td>
																		<c:choose>
																			<c:when test="${not empty liite.selite}">
																				<c:out value="${liite.selite}" />
																			</c:when>
																			<c:otherwise><span class="text-muted">-</span></c:otherwise>
																		</c:choose>
																	</td>
																	<td><c:out value="${liite.latausaika.toString().substring(0, 10)}" /></td>
																	<td class="text-end">
																		<a class="btn btn-sm btn-outline-secondary"
																			href="${pageContext.request.contextPath}/asiakas/${asiakas.id}/liite/${liite.id}/lataa">Lataa</a>
																		<form class="d-inline" method="post"
																			action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/liite/${liite.id}/poista"
																			onsubmit="return confirm('Haluatko varmasti poistaa tämän liitetiedoston?');">
																			<button class="btn btn-sm btn-outline-danger" type="submit">Poista</button>
																		</form>
																	</td>
																</tr>
															</c:forEach>
														</tbody>
													</table>
												</div>
											</c:when>
											<c:otherwise>
												<p class="text-muted small mb-0">Asiakkaalle ei ole vielä lisätty liitetiedostoja.</p>
											</c:otherwise>
										</c:choose>
									</div>
								</div>
							</div>
							</c:if>

							<!-- ASIAKKAAN TALLENNETUT SOPIMUKSET -->
							<c:if test="${not empty sopimukset}">
							<div class="row g-4 mb-4">
								<div class="col-12">
									<div class="border bg-white p-3 rounded-3">
										<h3 class="fw-bold h5 text-dark mb-3">Tallennetut sopimukset (${sopimukset.size()})</h3>
										<c:choose>
											<c:when test="${not empty sopimukset}">
												<div class="table-responsive">
													<table class="table table-sm table-hover mb-0 align-middle">
														<thead class="table-light">
															<tr>
																<th>Sopimus</th>
																<th>Luotu</th>
																<th class="text-end">Toiminnot</th>
															</tr>
														</thead>
														<tbody>
															<c:forEach var="sopimus" items="${sopimukset}">
																<tr>
																	<td><c:out value="${sopimus.tiedostonNimi}" /></td>
																	<td><c:out value="${sopimus.latausaika.toString().substring(0, 10)}" /></td>
																	<td class="text-end">
																		<a class="btn btn-sm btn-outline-secondary"
																			href="${pageContext.request.contextPath}/asiakas/${asiakas.id}/sopimus/${sopimus.id}/lataa">Lataa PDF</a>
																		<a class="btn btn-sm btn-outline-primary"
																			href="${pageContext.request.contextPath}/asiakas/${asiakas.id}/sopimus/${sopimus.id}/muokkaa">Muokkaa</a>
																		<form class="d-inline" method="post"
																			action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/sopimus/${sopimus.id}/poista"
																			onsubmit="return confirm('Haluatko varmasti poistaa tämän sopimuksen?');">
																			<button class="btn btn-sm btn-outline-danger" type="submit">Poista</button>
																		</form>
																	</td>
																</tr>
															</c:forEach>
														</tbody>
													</table>
												</div>
											</c:when>
											<c:otherwise>
												<p class="text-muted small mb-0">Asiakkaalle ei ole vielä luotu sopimuksia.</p>
											</c:otherwise>
										</c:choose>
									</div>
								</div>
							</div>
							</c:if>

						</div>
						<!-- /profile-card pääsulku -->
					</div>
					<!-- /container pääsulku -->
					<!-- ==================== MODAL-IKKUNAT ==================== -->

					<!-- MODAL: ASIAKASLIITETIEDOSTON LISÄÄMINEN -->
					<div class="modal fade" id="lisaaLiiteModal" tabindex="-1"
						aria-labelledby="lisaaLiiteModalLabel" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<form action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/liite"
									method="post" enctype="multipart/form-data">
									<div class="modal-header bg-warning">
										<h5 class="modal-title fw-bold" id="lisaaLiiteModalLabel">Lisää liitetiedosto</h5>
										<button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Sulje"></button>
									</div>
									<div class="modal-body p-4">
										<label class="form-label fw-semibold" for="asiakasLiiteTiedosto">Valitse tiedosto</label>
										<input class="form-control" id="asiakasLiiteTiedosto" name="tiedosto"
											type="file" required>
										<div class="form-text">Suurin sallittu tiedostokoko on 50 Mt.</div>
										<div id="asiakasLiiteDropzone"
											class="border rounded-3 bg-light p-4 mt-3 text-center text-secondary"
											style="border-style: dashed !important; transition: background-color 0.15s ease;"
											aria-live="polite">
											<span id="asiakasLiiteDropzoneTeksti">Tai pudota yksi tiedosto tähän</span>
										</div>
										<div class="mt-3">
											<label class="form-label fw-semibold" for="asiakasLiiteSelite">Selite (vapaaehtoinen)</label>
											<input class="form-control" id="asiakasLiiteSelite" name="selite"
												type="text" placeholder="Esim. allekirjoitettu sopimus">
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-warning fw-bold">Lisää liitetiedosto</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: UUDEN PALVELUSOPIMUKSEN LUONTI -->
					<div class="modal fade" id="lisaaSopimusModal" tabindex="-1"
						aria-labelledby="lisaaSopimusModalLabel" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered modal-lg modal-dialog-scrollable">
							<div class="modal-content border-0 shadow-lg">
								<form class="sopimuslomake"
									action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/sopimus" method="post">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="lisaaSopimusModalLabel">Luo palvelusopimus</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Sulje"></button>
									</div>
									<div class="modal-body p-4">
										<p class="text-muted small">Asiakkaan tiedot täytetään profiilista. Täytä sopimuksen sisältö sekä hinta- ja maksuehdot tapauskohtaisesti.</p>
										<div class="row g-3">
											<div class="col-md-6">
												<label class="form-label fw-bold small" for="sopimusPalveluntarjoaja">Palveluntarjoaja *</label>
												<input id="sopimusPalveluntarjoaja" class="form-control" name="palveluntarjoajanNimi"
													value="<c:out value='${not empty sopimusLomake ? sopimusLomake.palveluntarjoajanNimi : yritystiedot.nimi}'/>" maxlength="150" required>
											</div>
											<div class="col-md-6">
												<label class="form-label fw-bold small" for="sopimusYTunnus">Palveluntarjoajan Y-tunnus *</label>
												<input id="sopimusYTunnus" class="form-control" name="palveluntarjoajanYTunnus"
													value="<c:out value='${not empty sopimusLomake ? sopimusLomake.palveluntarjoajanYTunnus : yritystiedot.yTunnus}'/>" maxlength="20" required>
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small" for="sopimusOsoite">Palveluntarjoajan osoite *</label>
												<input id="sopimusOsoite" class="form-control" name="palveluntarjoajanOsoite"
													value="<c:out value='${not empty sopimusLomake ? sopimusLomake.palveluntarjoajanOsoite : yritystiedot.osoite}'/>" maxlength="250" required>
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small" for="sopimusKohdeJaSisalto">2. Sopimuksen kohde ja sisältö *</label>
												<textarea id="sopimusKohdeJaSisalto" class="form-control" name="sopimuksenKohdeJaSisalto"
													rows="5" maxlength="5000" required><c:out value="${sopimusLomake.sopimuksenKohdeJaSisalto}" /></textarea>
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small" for="sopimusHintaJaMaksuehdot">3. Palvelun hinta ja maksuehdot *</label>
												<textarea id="sopimusHintaJaMaksuehdot" class="form-control" name="hintaJaMaksuehdot"
													rows="5" maxlength="5000" required><c:out value="${sopimusLomake.hintaJaMaksuehdot}" /></textarea>
											</div>
											<div class="col-md-4">
												<label class="form-label fw-bold small" for="sopimusAloituspaiva">Sopimus alkaa *</label>
												<input id="sopimusAloituspaiva" class="form-control" type="date" name="aloituspaiva"
													value="${not empty sopimusLomake ? sopimusLomake.aloituspaiva : sopimusPaivamaara}" required>
											</div>
											<div class="col-md-4">
												<label class="form-label fw-bold small" for="sopimusEdustaja">Asiakkaan edustaja *</label>
												<input id="sopimusEdustaja" class="form-control" name="asiakkaanEdustaja"
													value="<c:out value='${sopimusLomake.asiakkaanEdustaja}'/>"
													list="sopimusYhteyshenkilot" maxlength="150" required>
												<datalist id="sopimusYhteyshenkilot">
													<c:forEach var="yhteyshenkilo" items="${yhteyshenkilot}">
														<option value="<c:out value='${yhteyshenkilo.nimi}'/>"></option>
													</c:forEach>
												</datalist>
											</div>
											<div class="col-md-6">
												<label class="form-label fw-bold small" for="sopimusOmaEdustaja">Palveluntarjoajan edustaja *</label>
												<input id="sopimusOmaEdustaja" class="form-control" name="palveluntarjoajanEdustaja"
													value="<c:out value='${not empty sopimusLomake ? sopimusLomake.palveluntarjoajanEdustaja : palveluntarjoajanEdustaja}'/>" maxlength="150" required>
											</div>
											<div class="col-12">
												<fieldset>
													<legend class="form-label fw-bold small">Allekirjoitustapa *</legend>
													<div class="form-check">
														<input class="form-check-input" type="radio" name="allekirjoitustapa"
															id="sopimusPaperinen" value="paperinen"
															${empty sopimusLomake || sopimusLomake.allekirjoitustapa == 'paperinen' ? 'checked' : ''}>
														<label class="form-check-label" for="sopimusPaperinen">Kaksi paperikappaletta</label>
													</div>
													<div class="form-check">
														<input class="form-check-input" type="radio" name="allekirjoitustapa"
															id="sopimusSahkoinen" value="sahkoinen"
															${sopimusLomake.allekirjoitustapa == 'sahkoinen' ? 'checked' : ''}>
														<label class="form-check-label" for="sopimusSahkoinen">Sähköinen allekirjoitus</label>
													</div>
												</fieldset>
											</div>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold">Luo ja tallenna sopimus</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: KESKITETTY ASIAKASTUOTTEEN MUOKKAUS -->
					<div class="modal fade" id="keskitettyMuokkaaPalveluModal" tabindex="-1" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<div class="modal-header bg-primary text-white">
									<h5 class="modal-title fw-bold" id="muokkaaOtsikko">Muokkaa
										riviä</h5>
									<button type="button" class="btn-close btn-close-white"
										data-bs-dismiss="modal"></button>
								</div>
								<form id="muokkaaPalveluForm" action="" method="post">
									<input type="hidden" name="asiakasId" value="${asiakas.id}">
									<input type="hidden" id="muokkaaPvm" name="ostopaivamaara">

									<div class="modal-body p-4">
										<div class="mb-3">
											<label class="form-label small fw-bold text-secondary">Tuote
												/ Palvelu</label> <input type="text" class="form-control bg-light"
												id="muokkaaTuoteNimi" readonly>
										</div>
										<div class="row">
											<div class="col-md-6 mb-3">
												<label class="form-label small fw-bold text-secondary">Määrä</label>
												<input type="number" min="0.01" step="0.01" class="form-control" id="muokkaaMaara"
													name="maara" required>
											</div>
											<div class="col-md-6 mb-3">
												<label class="form-label small fw-bold text-secondary">Myyntihinta
													(€)</label> <input type="number" step="0.01" min="0"
													class="form-control" id="muokkaaHinta" name="myyntihinta" required>
											</div>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold px-4">Tallenna
											muutokset</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: POISTON VARMISTUS -->
					<div class="modal fade" id="varmistaPoistoModal" tabindex="-1" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<div class="modal-header bg-danger text-white">
									<h5 class="modal-title fw-bold">Varmista poisto</h5>
									<button type="button" class="btn-close btn-close-white"
										data-bs-dismiss="modal"></button>
								</div>
								<div class="modal-body p-4">
									<p>
										Haluatko varmasti poistaa tuotteen <strong id="poistettavaTuoteNimi"></strong>
										asiakkaan kortilta?
									</p>
									<p class="text-danger small fw-semibold mb-0">Tämä poistaa
										tuotteen pysyvästi asiakkaan ostohistoriasta.</p>
								</div>
								<div class="modal-footer bg-light">
									<button type="button" class="btn btn-secondary"
										data-bs-dismiss="modal">Peruuta</button>
									<form id="poistaPalveluForm" action="" method="post" style="display: inline;">
										<button type="submit" class="btn btn-danger fw-bold px-4">Kyllä,
											poista tuote</button>
									</form>
								</div>
							</div>
						</div>
					</div>

					<!-- MODAL: UUDEN PALVELUYKSIKÖN LISÄÄMINEN -->
					<div class="modal fade" id="lisaaPalveluyksikkoModal" tabindex="-1"
						aria-labelledby="lisaaPalveluyksikkoModalLabel" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered modal-lg">
							<div class="modal-content border-0 shadow-lg">
								<form
									action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/lisaa-palveluyksikko"
									method="post">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="lisaaPalveluyksikkoModalLabel">Lisää
											uusi palveluyksikkö</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Close"></button>
									</div>
									<div class="modal-body p-4 text-start">
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary small">Palveluyksikön
												/ Toimipisteen nimi *</label> <input type="text" class="form-control"
												name="nimi" placeholder="esim. Hoivakoti Hopeatähti tai Osasto B"
												required>
										</div>

										<!-- 🔌 UUSI: Toimipisteen oma Y-tunnus uuden yksikön lomakkeelle -->
										<div class="mb-3">
											<label class="form-label text-dark small fw-normal mb-1">Y-tunnus
												(Toimipistekohtainen)</label>
											<input type="text" class="form-control bg-white" name="yTunnus"
												maxlength="9" placeholder="esim. 1234567-8">
										</div>

										<div class="row g-3">
											<div class="col-md-6 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Hyvinvointialue</label>
												<select class="form-select" name="hyvinvointialue">
													<option value="">-- Valitse hyvinvointialue (jos eri)
														--</option>
													<c:forEach var="alue" items="${hyvinvointialueet}">
														<option value="${alue}">${alue.nimi}</option>
													</c:forEach>
												</select>
											</div>
											<div class="col-md-6 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Katuosoite</label>
												<input type="text" class="form-control" name="katuosoite"
													placeholder="esim. Puistotie 4">
											</div>
										</div>
										<div class="row g-3">
											<div class="col-md-4 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Postinumero</label>
												<input type="text" class="form-control" name="postinumero"
													placeholder="00100" maxlength="10">
											</div>
											<div class="col-md-8 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Postitoimipaikka</label>
												<input type="text" class="form-control" name="postitoimipaikka"
													placeholder="Helsinki">
											</div>
										</div>

										<div class="row g-3">
											<div class="col-md-6 mb-3">
												<label class="form-label fw-bold text-secondary small">Yksikön
													puhelinnumero</label> <input type="tel" class="form-control"
													name="puhelin" placeholder="esim. 040 123 4567">
											</div>
											<div class="col-md-6 mb-3">
												<label class="form-label fw-bold text-secondary small">Yksikön
													sähköposti</label> <input type="email" class="form-control"
													name="sahkoposti" placeholder="yksikko@yritys.fi">
											</div>
										</div>

										<div class="p-3 bg-light rounded-3 border mb-3 mt-2">
											<h6 class="fw-bold text-uppercase text-secondary mb-3"
												style="font-size: 0.75em; letter-spacing: 0.5px;">👤
												Yksikön yhteyshenkilö / Vastuuhenkilö</h6>
											<div class="mb-3">
												<label class="form-label text-dark small fw-normal mb-1">Yhteyshenkilön
													nimi</label> <input type="text" class="form-control bg-white"
													name="yhNimi" placeholder="esim. Johanna Jokinen">
											</div>
											<div class="mb-3">
												<label class="form-label text-dark small fw-normal mb-1">Rooli
													/ Nimike</label> <input type="text" class="form-control bg-white"
													name="yhRooli"
													placeholder="esim. Yksikönjohtaja tai Vastaava hoitaja">
											</div>
											<div class="row g-3">
												<div class="col-md-6 mb-2">
													<label class="form-label text-dark small fw-normal mb-1">Suora
														puhelinnumero</label> <input type="tel"
														class="form-control bg-white" name="yhPuhelin"
														placeholder="040 123 4567">
												</div>
												<div class="col-md-6 mb-2">
													<label class="form-label text-dark small fw-normal mb-1">Suora
														sähköposti</label> <input type="email"
														class="form-control bg-white" name="yhSahkoposti"
														placeholder="johanna.jokinen@yritys.fi">
												</div>
											</div>
										</div>

										<div class="mb-3">
											<label class="form-label fw-bold text-secondary small">Lisätiedot
												/ Yksikön kuvaus</label>
											<textarea class="form-control" name="kuvaus" rows="3"
												placeholder="Kirjoita tähän vapaamuotoisia huomioita..."></textarea>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-success fw-bold px-4">Tallenna
											yksikkö</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: PALVELUYKSIKÖN MUOKKAUS -->
					<div class="modal fade" id="muokkaaPyModal" tabindex="-1" aria-labelledby="muokkaaPyModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered modal-lg">
							<div class="modal-content border-0 shadow-lg">
								<form id="muokkaaPyForm" method="post" action="">
									<input type="hidden" name="asiakasId" value="${asiakas.id}">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="muokkaaPyModalLabel">Muokkaa
											palveluyksikköä</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Close"></button>
									</div>
									<div class="modal-body p-4 text-start">
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary small">Palveluyksikön
												/ Toimipisteen nimi *</label> <input type="text" class="form-control"
												id="pyNimi" name="nimi" required>
										</div>

										<!-- 🔌 UUSI: Y-tunnuslaatikko muokkauslomakkeelle -->
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary small">Y-tunnus
												(Toimipistekohtainen)</label>
											<input type="text" class="form-control" id="pyYTunnus" name="yTunnus"
												maxlength="9" placeholder="esim. 1234567-8">
										</div>

										<div class="row g-3">
											<div class="col-md-6 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Hyvinvointialue</label>
												<select class="form-select" id="pyHyvinvointialue"
													name="hyvinvointialue">
													<option value="">-- Valitse hyvinvointialue --</option>
													<c:forEach var="alue" items="${hyvinvointialueet}">
														<option value="${alue}">${alue.nimi}</option>
													</c:forEach>
												</select>
											</div>
											<div class="col-md-6 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Katuosoite</label>
												<input type="text" class="form-control" id="pyKatuosoite"
													name="katuosoite">
											</div>
										</div>

										<div class="row g-3">
											<div class="col-md-4 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Postinumero</label>
												<input type="text" class="form-control" id="pyPostinumero"
													name="postinumero" maxlength="10">
											</div>
											<div class="col-md-8 mb-3">
												<label
													class="form-label fw-bold text-secondary small">Postitoimipaikka</label>
												<input type="text" class="form-control" id="pyPostitoimipaikka"
													name="postitoimipaikka">
											</div>
										</div>

										<div class="row g-3">
											<div class="col-md-6 mb-3">
												<label class="form-label fw-bold text-secondary small">Yksikön
													puhelinnumero</label> <input type="tel" class="form-control"
													id="pyPuhelin" name="puhelin">
											</div>
											<div class="col-md-6 mb-3">
												<label class="form-label fw-bold text-secondary small">Yksikön
													sähköposti</label> <input type="email" class="form-control"
													id="pySahkoposti" name="sahkoposti">
											</div>
										</div>

										<div class="mb-3">
											<label class="form-label fw-bold text-secondary small">Lisätiedot
												/ Yksikön kuvaus</label>
											<textarea class="form-control" id="pyKuvaus" name="kuvaus"
												rows="3"></textarea>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold px-4">Tallenna
											muutokset</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: LISÄÄ TUOTE MODAL -->
					<div class="modal fade" id="lisaaTuoteModal" tabindex="-1" aria-labelledby="lisaaTuoteModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<div class="modal-header bg-dark text-white">
									<h5 class="modal-title fw-bold" id="lisaaTuoteModalLabel">Kirjaa
										tuotemyynti asiakkaalle</h5>
									<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
										aria-label="Sulje"></button>
								</div>
								<form action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/lisaa-tuote"
									method="post">
									<div class="modal-body p-4">
										<div class="mb-3">
											<label for="tuoteId" class="form-label fw-bold small text-secondary">Valitse
												tuote / palvelu</label> <select class="form-select" id="tuoteId"
												name="tuoteId" required>
												<option value="" disabled selected>-- Valitse
													tuoterekisteristä --</option>
												<c:forEach var="tuote" items="${kaikkiTuotteet}">
													<option value="${tuote.id}" data-hinta="${tuote.hinta}">${tuote.nimi}
														(${tuote.hinta} € / ${tuote.yksikko.lyhenne})</option>
												</c:forEach>
											</select>
										</div>
										<div class="mb-3">
											<label for="asiakasMyyntihinta"
												class="form-label fw-bold small text-secondary">Asiakaskohtainen yksikköhinta (€)</label>
											<input type="number" class="form-control" id="asiakasMyyntihinta"
												name="myyntihinta" min="0" step="0.01" required>
											<div class="form-text text-muted small">Oletuksena tuotteen hinta. Muutos vaikuttaa vain tämän asiakkaan myyntiriviin.</div>
										</div>
										<div class="mb-3">
											<label for="maara"
												class="form-label fw-bold small text-secondary">Määrä</label> <input
												type="number" class="form-control" id="maara" name="maara" value="1"
												min="0.01" step="0.01" required>
										</div>
										<div class="mb-3">
											<label for="ostopaivamaara"
												class="form-label fw-bold small text-secondary">Myynti-
												/ ostopäivä</label> <input type="date" class="form-control"
												id="ostopaivamaara" name="ostopaivamaara"
												value="<%=java.time.LocalDate.now()%>">
											<div class="form-text text-muted small">Jätä ennalleen, jos
												myynti tapahtuu tänään.</div>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-success fw-bold px-4">Tallenna
											myynti</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: LISÄÄ TEHTÄVÄ -->
					<div class="modal fade" id="lisaaTehtavaModal" tabindex="-1"
						aria-labelledby="lisaaTehtavaModalLabel" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<form action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/tehtava/lisaa"
									method="post">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="lisaaTehtavaModalLabel">Lisää uusi tehtävä</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Sulje"></button>
									</div>
									<div class="modal-body p-4">
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary" for="tehtavaOtsikko">Otsikko *</label>
											<input class="form-control" id="tehtavaOtsikko" name="otsikko" type="text"
												maxlength="200" required placeholder="Esimerkiksi: Muista ottaa yhteyttä">
										</div>
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary" for="tehtavaKuvaus">Tehtävän kuvaus *</label>
											<textarea class="form-control" id="tehtavaKuvaus" name="kuvaus" rows="5"
												required placeholder="Kirjoita tehtävän sisältö tai lisätiedot..."></textarea>
										</div>
										<div class="row g-3">
											<div class="col-md-6">
												<label class="form-label fw-bold text-secondary" for="tehtavaLuontipaivamaara">Luontipäivämäärä *</label>
												<input class="form-control" id="tehtavaLuontipaivamaara" name="luontipaivamaara"
													type="date" value="${tehtavanLuontipaivamaara}" required>
											</div>
											<div class="col-md-6">
												<label class="form-label fw-bold text-secondary" for="tehtavaMaarapaiva">Määräpäivä *</label>
												<input class="form-control" id="tehtavaMaarapaiva" name="maarapaiva"
													type="date" value="${tehtavanLuontipaivamaara}" required>
											</div>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold">Tallenna tehtävä</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: MUOKKAA TEHTÄVÄÄ -->
					<div class="modal fade" id="muokkaaTehtavaModal" tabindex="-1"
						aria-labelledby="muokkaaTehtavaModalLabel" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<form id="muokkaaTehtavaForm" method="post" action="">
									<input type="hidden" name="asiakasId" value="${asiakas.id}">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="muokkaaTehtavaModalLabel">Muokkaa tehtävää</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Sulje"></button>
									</div>
									<div class="modal-body p-4">
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary" for="muokkaaTehtavaOtsikko">Otsikko *</label>
											<input class="form-control" id="muokkaaTehtavaOtsikko" name="otsikko" type="text"
												maxlength="200" required>
										</div>
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary" for="muokkaaTehtavaKuvaus">Tehtävän kuvaus *</label>
											<textarea class="form-control" id="muokkaaTehtavaKuvaus" name="kuvaus" rows="5"
												required></textarea>
										</div>
										<div class="row g-3">
											<div class="col-md-6">
												<label class="form-label fw-bold text-secondary" for="muokkaaTehtavaLuonti">Luontipäivämäärä *</label>
												<input class="form-control" id="muokkaaTehtavaLuonti" name="luontipaivamaara"
													type="date" required>
											</div>
											<div class="col-md-6">
												<label class="form-label fw-bold text-secondary" for="muokkaaTehtavaMaarapaiva">Määräpäivä *</label>
												<input class="form-control" id="muokkaaTehtavaMaarapaiva" name="maarapaiva"
													type="date" required>
											</div>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold">Tallenna muutokset</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: LISÄÄ LOKIMERKINTÄ -->
					<div class="modal fade" id="lisaaKirjausModal" tabindex="-1"
						aria-labelledby="lisaaKirjausModalLabel" aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<form action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/lisaa-kirjaus"
									method="post">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="lisaaKirjausModalLabel">Lisää
											uusi lokimerkintä</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Close"></button>
									</div>
									<div class="modal-body p-4">
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary" for="kirjauksenPaivamaara">
												Tapahtumapäivä *</label>
											<input class="form-control" id="kirjauksenPaivamaara" name="tapahtumaPaivamaara"
												type="date" value="${kirjauksenPaivamaara}" required>
										</div>
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary">Muistiinpanot
												/ Tapahtumatiedot *</label>
											<textarea class="form-control" name="teksti" rows="5" required
												placeholder="Kirjoita tähän lokimerkinnän sisältö..."></textarea>
										</div>

										<!-- 🔌 UUSI: ALASVETOVALIKKO HAKULUOKITTELUILLE / KIRJAUSTYYPEILLE -->
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary">Kirjaustyyppi /
												Hakuluokitus *</label>
											<select class="form-select" name="kirjaustyyppiId" required>
												<option value="">-- Valitse tyyppi --</option>
												<c:forEach items="${kirjaustyypit}" var="kt">
													<option value="${kt.id}">${kt.nimi}</option>
												</c:forEach>
											</select>
											<div class="form-text small text-muted">Tyyppi on pakollinen.
												Valitse kirjaustyyppi ennen tallennusta.</div>
										</div>

										<!-- 💡 VALINTARUUTU TÄRKEILLE MERKINNÖILLE -->
										<div
											class="form-check form-switch p-3 bg-warning bg-opacity-10 border border-warning border-opacity-25 rounded-3 mb-3">
											<input class="form-check-input ms-0 me-2" type="checkbox" id="tarkea"
												name="tarkea" value="true"> <label
												class="form-check-label fw-bold text-warning-dark small" for="tarkea">
												⚠️ Merkitse tämä kirjaus tärkeäksi /
												huomionarvoiseksi </label>
										</div>

										<!-- 🔗 JIRA-TYYLINEN LINKITYS SAMANLAISEEN MERKINTÄÄN / SOPIMUKSEEN -->
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary"> <i
													class="bi bi-link-45deg"></i> Liittyykö tämä aiemmin sovittuun
												asiaan? (Valinnainen)
											</label> <select class="form-select" name="linkitettavaId">
												<option value="">-- Ei linkitystä (Uusi erillinen asia)
													--</option>
												<c:forEach items="${kaikkiViimeisymmatKirjaukset}" var="vanhaKirjaus">
													<%-- Näytetään muiden asiakkaiden merkinnät kytkemistä varten --%>
														<c:if test="${vanhaKirjaus.asiakas.id != asiakas.id}">
															<option value="${vanhaKirjaus.id}">
																${vanhaKirjaus.asiakas.nimi}:
																${vanhaKirjaus.teksti.length() > 40 ?
																vanhaKirjaus.teksti.substring(0,40).concat('...') :
																vanhaKirjaus.teksti}
															</option>
														</c:if>
												</c:forEach>
											</select>
											<div class="form-text small text-muted">Jos toisen
												asiakkaan kanssa on sovittu tai kirjattu sama asia, voit
												linkittää merkinnät tästä toisiinsa.</div>
										</div>

									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold">Tallenna
											kirjaus</button>
									</div>
								</form>
							</div>
						</div>
					</div>


					<!-- MODAL: MUOKKAA LOKIMERKINTÄÄ -->
					<div class="modal fade" id="muokkaaLokiModal" tabindex="-1" aria-labelledby="muokkaaLokiModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<form id="muokkaaLokiForm" method="post" action="">
									<input type="hidden" name="asiakasId" value="${asiakas.id}">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="muokkaaLokiModalLabel">Muokkaa
											lokimerkintää</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Close"></button>
									</div>
									<div class="modal-body p-4">
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary" for="lokiPaivamaara">
												Tapahtumapäivä *</label>
											<input class="form-control" id="lokiPaivamaara" name="tapahtumaPaivamaara"
												type="date" required>
										</div>
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary">Muistiinpanot
												/ Tapahtumatiedot *</label>
											<textarea class="form-control" id="lokiTeksti" name="teksti" rows="5"
												required></textarea>
										</div>

										<!-- 🔌 UUSI: ALASVETOVALIKKO HAKULUOKITTELUILLE / KIRJAUSTYYPEILLE -->
										<div class="mb-3">
											<label class="form-label fw-bold text-secondary">Kirjaustyyppi /
												Hakuluokitus *</label>
											<select class="form-select" id="lokiKirjaustyyppiId" name="kirjaustyyppiId" required>
												<option value="">-- Valitse tyyppi --</option>
												<c:forEach items="${kirjaustyypit}" var="kt">
													<option value="${kt.id}">${kt.nimi}</option>
												</c:forEach>
											</select>
										</div>

										<!-- 🔗 JIRA-TYYLINEN LINKITYKSEN MUOKKAUS -->
										<div class="mb-3 mt-3">
											<label class="form-label fw-bold text-secondary"> <i
													class="bi bi-link-45deg"></i> Liittyykö tämä aiemmin sovittuun
												asiaan? (Valinnainen)
											</label> <select class="form-select" id="lokiLinkitettavaId"
												name="linkitettavaId">
												<option value="">-- Ei linkitystä (Uusi erillinen asia)
													--</option>
												<c:forEach items="${kaikkiViimeisymmatKirjaukset}" var="vanhaKirjaus">
													<%-- Estetään linkitys tämän saman asiakkaan omiin muihin riveihin
														--%>
														<c:if test="${vanhaKirjaus.asiakas.id != asiakas.id}">
															<option value="${vanhaKirjaus.id}">
																${vanhaKirjaus.asiakas.nimi}:
																${vanhaKirjaus.teksti.length() > 40 ?
																vanhaKirjaus.teksti.substring(0,40).concat('...') :
																vanhaKirjaus.teksti}
															</option>
														</c:if>
												</c:forEach>
											</select>
										</div>

									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold">Tallenna
											muutokset</button>
									</div>
								</form>
							</div>
						</div>
					</div>



					<!-- MODAL: UUDEN YHTEYSHENKILÖN LISÄÄMINEN -->
					<div class="modal fade" id="lisaaYhModal" tabindex="-1" aria-labelledby="lisaaYhModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<form method="post"
									action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/lisaa-yhteyshenkilo">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="lisaaYhModalLabel">Lisää
											uusi yhteyshenkilö</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Close"></button>
									</div>
									<div class="modal-body p-4">
										<div class="mb-3">
											<label class="form-label fw-bold small text-secondary">Nimi
												*</label> <input type="text" class="form-control" name="nimi"
												placeholder="Yhteyshenkilön nimi" required>
										</div>
										<div class="mb-3">
											<label class="form-label fw-bold small text-secondary">Rooli
												/ Nimike</label> <input type="text" class="form-control" name="rooli"
												placeholder="esim. Toimitusjohtaja">
										</div>
										<div class="mb-3">
											<label class="form-label fw-bold small text-secondary">Sähköposti</label>
											<input type="email" class="form-control" name="sahkoposti"
												placeholder="esim. nimi@yritys.fi">
										</div>
										<div class="mb-3">
											<label class="form-label fw-bold small text-secondary">Puhelin</label>
											<input type="text" class="form-control" name="puhelin"
												placeholder="Puhelinnumero">
										</div>
										<div class="mb-3 pt-2 border-top">
											<label class="form-label fw-bold text-secondary small">Kohdistetaanko
												tiettyyn palveluyksikköön?</label> <select class="form-select"
												name="palveluyksikkoId">
												<option value="">-- Yleinen organisaatiotason kontakti
													--</option>
												<option value="ORGANISAATION_PAAYHTEYSHENKILO">Organisaation pääyhteyshenkilö</option>
												<c:forEach var="yksikko" items="${asiakas.palveluyksikot}">
													<option value="${yksikko.id}">${yksikko.nimi}</option>
												</c:forEach>
											</select>
											<div class="form-text text-muted small">Jos jätät tämän
												tyhjäksi, henkilö näkyy yrityksen yleisissä yhteystiedoissa.</div>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-success fw-bold">Tallenna
											yhteyshenkilö</button>
									</div>
								</form>
							</div>
						</div>
					</div>

					<!-- MODAL: YHTEYSHENKILÖN MUOKKAUS -->
					<div class="modal fade" id="muokkaaYhModal" tabindex="-1" aria-labelledby="muokkaaYhModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-dialog-centered">
							<div class="modal-content border-0 shadow-lg">
								<form id="muokkaaYhForm" method="post" action="">
									<input type="hidden" name="asiakasId" value="${asiakas.id}">
									<div class="modal-header bg-dark text-white">
										<h5 class="modal-title fw-bold" id="muokkaaYhModalLabel">Muokkaa
											yhteyshenkilöä</h5>
										<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
											aria-label="Close"></button>
									</div>
									<div class="modal-body p-4">
										<div class="mb-3">
											<label for="yhNimi"
												class="form-label fw-bold small text-secondary">Nimi</label> <input
												type="text" class="form-control" id="yhNimi" name="nimi" required>
										</div>
										<div class="mb-3">
											<label for="yhRooli" class="form-label fw-bold small text-secondary">Rooli /
												Nimike</label> <input type="text" class="form-control" id="yhRooli"
												name="rooli">
										</div>
										<div class="mb-3">
											<label for="yhSahkoposti"
												class="form-label fw-bold small text-secondary">Sähköposti</label>
											<input type="email" class="form-control" id="yhSahkoposti"
												name="sahkoposti">
										</div>
										<div class="mb-3">
											<label for="yhPuhelin"
												class="form-label fw-bold small text-secondary">Puhelin</label>
											<input type="text" class="form-control" id="yhPuhelin" name="puhelin">
										</div>
										<div class="mb-3 pt-2 border-top">
											<label for="yhPalveluyksikko"
												class="form-label fw-bold text-secondary small">Kohdistetaanko
												tiettyyn palveluyksikköön?</label> <select class="form-select"
												id="yhPalveluyksikko" name="palveluyksikkoId">
												<option value="">-- Yleinen organisaatiotason yhteyshenkilö
													--</option>
												<option value="ORGANISAATION_PAAYHTEYSHENKILO">Organisaation pääyhteyshenkilö</option>
												<c:forEach var="yksikko" items="${asiakas.palveluyksikot}">
													<option value="${yksikko.id}">${yksikko.nimi}</option>
												</c:forEach>
											</select>
											<div class="form-text text-muted small">Valitse tyhjä, jos yhteyshenkilö ei kuulu palveluyksikköön. Pääyhteyshenkilö on organisaatiotason yhteyshenkilö.</div>
										</div>
									</div>
									<div class="modal-footer bg-light">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit" class="btn btn-primary fw-bold">Tallenna
											muutokset</button>
									</div>
								</form>
							</div>
						</div>
					</div>
					<!-- MODAL: ASIAKASTIETOJEN KOKONAISMUOKKAUS -->
					<div class="modal fade" id="muokkaaAsiakasModal" tabindex="-1"
						aria-labelledby="muokkaaAsiakasModalLabel" aria-hidden="true">
						<div class="modal-dialog modal-lg modal-dialog-centered">
							<div class="modal-content rounded-3 shadow border-0 text-dark">
								<div class="modal-header bg-dark text-white border-bottom">
									<h5 class="modal-title fw-bold" id="muokkaaAsiakasModalLabel">✏️
										Muokkaa asiakkaan tietoja</h5>
									<span class="badge bg-secondary ms-2">ID #${asiakas.id}</span>
									<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
										aria-label="Sulje"></button>
								</div>
								<form action="${pageContext.request.contextPath}/asiakas/${asiakas.id}/muokkaa"
									method="post">
									<input type="hidden" name="returnPage" value="${asiakaslistanPaluusivu}">
									<div class="modal-body p-4">
										<div class="row g-3">
											<div class="col-12">
												<label class="form-label fw-bold small text-secondary">Asiakkaan
													/ Yrityksen nimi <span class="text-danger">*</span>
												</label> <input type="text" class="form-control form-control-sm"
													name="nimi" value="${asiakas.nimi}" required>
											</div>
											<div class="col-md-6">
												<label for="muokkaaHyvinvointialue"
													class="form-label fw-bold small text-secondary">Hyvinvointialueet</label>
												<select class="form-select" id="muokkaaHyvinvointialue"
													name="hyvinvointialueet" multiple size="5">
													<c:forEach var="alue" items="${hyvinvointialueet}">
														<option value="${alue}" <c:if test="${asiakas.hyvinvointialueet.contains(alue)}">selected</c:if>>${alue.nimi}</option>
													</c:forEach>
												</select>
												<div class="form-text">Voit valita useita alueita pitämällä Ctrl-näppäintä (Macilla Cmd) painettuna.</div>
											</div>
											<div class="col-md-6">
												<label class="form-label fw-bold small text-secondary">Y-tunnus</label>
												<input type="text" class="form-control form-control-sm" id="yTunnus"
													name="yTunnus" placeholder="esim. 1234567-8" maxlength="9"
													value="${asiakas.yTunnus}">
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small text-secondary">Käytössä oleva potilastietojärjestelmä</label>
												<div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-1">
													<c:forEach var="jarjestelma" items="${potilastietojarjestelmat}">
														<div class="col">
															<div class="form-check">
																<input class="form-check-input potilastietojarjestelma-valinta" type="checkbox"
																	name="potilastietojarjestelmat" value="${jarjestelma.name()}"
																	id="muokkaaPtk${jarjestelma.name()}"
																	<c:if test="${asiakas.potilastietojarjestelmat.contains(jarjestelma)}">checked</c:if>
																	<c:if test="${jarjestelma.name() == 'EI_TIEDOSSA'}">data-ei-tiedossa="true"</c:if>>
																<label class="form-check-label" for="muokkaaPtk${jarjestelma.name()}">${jarjestelma.nimi}</label>
															</div>
														</div>
													</c:forEach>
												</div>
											</div>
											<div class="col-md-6">
												<label
													class="form-label fw-bold small text-secondary">Puhelinnumero</label>
												<input type="tel" class="form-control form-control-sm" name="puhelin"
													value="${asiakas.puhelin}">
											</div>
											<div class="col-md-6">
												<label
													class="form-label fw-bold small text-secondary">Sähköposti</label>
												<input type="email" class="form-control form-control-sm"
													name="sahkoposti" value="${asiakas.sahkoposti}">
											</div>
											<div class="col-12">
												<label
													class="form-label fw-bold small text-secondary">Katuosoite</label>
												<input type="text" class="form-control form-control-sm"
													name="katuosoite" value="${asiakas.katuosoite}">
											</div>
											<div class="col-md-4">
												<label
													class="form-label fw-bold small text-secondary">Postinumero</label>
												<input type="text" class="form-control form-control-sm"
													name="postinumero" value="${asiakas.postinumero}" maxlength="10">
											</div>
											<div class="col-md-8">
												<label
													class="form-label fw-bold small text-secondary">Postitoimipaikka</label>
												<input type="text" class="form-control form-control-sm"
													name="postitoimipaikka" value="${asiakas.postitoimipaikka}">
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small text-secondary">Kotisivun
													osoite</label> <input type="url"
													class="form-control form-control-sm" name="kotisivu"
													value="${asiakas.kotisivu}" placeholder="https://">
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small text-secondary">Asiakkuuden
													tila myyntiputkessa</label> <select
													class="form-select form-select-sm" name="tila" required>
													<c:forEach var="tilaVaihtoehto" items="${tilat}">
														<option value="${tilaVaihtoehto}" <c:if
															test="${asiakas.tila == tilaVaihtoehto}">selected</c:if>
															>${tilaVaihtoehto.nayttorivi}</option>
													</c:forEach>
												</select>
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small text-secondary">Yritystyyppi</label>
												<div class="form-check">
													<input class="form-check-input" type="checkbox" name="kotihoitoyritys"
														value="true" id="muokkaaKotihoitoyritys"
														${asiakas.kotihoitoyritys ? 'checked' : ''}>
													<label class="form-check-label" for="muokkaaKotihoitoyritys">
														Kotihoitoyritys</label>
												</div>
												<div class="form-check">
													<input class="form-check-input" type="checkbox"
														name="asumispalveluyritys" value="true"
														id="muokkaaAsumispalveluyritys"
														${asiakas.asumispalveluyritys ? 'checked' : ''}>
													<label class="form-check-label" for="muokkaaAsumispalveluyritys">
														Asumispalveluyritys</label>
												</div>
											</div>
											<div class="col-12">
												<label class="form-label fw-bold small text-secondary">Toiminnan
													kuvaus / Toimiala</label>
												<textarea class="form-control form-control-sm" name="kuvaus"
													rows="3">${asiakas.kuvaus}</textarea>
											</div>
										</div>
									</div>
									<div class="modal-footer bg-light border-top d-flex justify-content-between">
										<button type="button" class="btn btn-sm btn-outline-secondary rounded-pill px-3"
											data-bs-dismiss="modal">Peruuta</button>
										<button type="submit"
											class="btn btn-sm btn-primary rounded-pill px-4 fw-bold">Tallenna
											muutokset</button>
									</div>
								</form>
							</div>
						</div>
					</div>


					<!--Scriptit alkaa-->

					<!-- SCRIPTS -->
					<script src="${pageContext.request.contextPath}/resources/bootstrap.bundle.min.js"></script>
					<script>
						var liiteTiedostoInput = document.getElementById('asiakasLiiteTiedosto');
						var liiteDropzone = document.getElementById('asiakasLiiteDropzone');
						var liiteDropzoneTeksti = document.getElementById('asiakasLiiteDropzoneTeksti');
						if (liiteTiedostoInput && liiteDropzone && liiteDropzoneTeksti) {
							var alkuperainenDropzoneTeksti = liiteDropzoneTeksti.textContent;
							liiteTiedostoInput.addEventListener('change', function () {
								liiteDropzoneTeksti.textContent = liiteTiedostoInput.files.length
									? 'Valittu: ' + liiteTiedostoInput.files[0].name
									: alkuperainenDropzoneTeksti;
							});
							['dragenter', 'dragover'].forEach(function (tapahtuma) {
								liiteDropzone.addEventListener(tapahtuma, function (event) {
									event.preventDefault();
									liiteDropzone.classList.add('border-primary', 'bg-primary-subtle');
								});
							});
							['dragleave', 'drop'].forEach(function (tapahtuma) {
								liiteDropzone.addEventListener(tapahtuma, function (event) {
									event.preventDefault();
									liiteDropzone.classList.remove('border-primary', 'bg-primary-subtle');
								});
							});
							liiteDropzone.addEventListener('drop', function (event) {
								var pudotetutTiedostot = event.dataTransfer && event.dataTransfer.files;
								if (!pudotetutTiedostot || pudotetutTiedostot.length === 0) {
									return;
								}
								var siirto = new DataTransfer();
								siirto.items.add(pudotetutTiedostot[0]);
								liiteTiedostoInput.files = siirto.files;
								liiteTiedostoInput.dispatchEvent(new Event('change', { bubbles: true }));
							});
						}

						document.querySelectorAll('.potilastietojarjestelma-valinta[data-ei-tiedossa="true"]').forEach(function (eiTiedossa) {
							var lomake = eiTiedossa.form;
							var valinnat = lomake.querySelectorAll('.potilastietojarjestelma-valinta');
							valinnat.forEach(function (valinta) {
								valinta.addEventListener('change', function () {
									if (valinta === eiTiedossa && eiTiedossa.checked) {
										valinnat.forEach(function (muuValinta) {
											if (muuValinta !== eiTiedossa) {
												muuValinta.checked = false;
											}
										});
									} else if (valinta !== eiTiedossa && valinta.checked) {
										eiTiedossa.checked = false;
									}
									if (!Array.prototype.some.call(valinnat, function (valittu) {
										return valittu.checked;
									})) {
										eiTiedossa.checked = true;
									}
								});
							});
						});

						const lisattavaTuoteSelect = document.getElementById('tuoteId');
						const asiakasMyyntihintaInput = document.getElementById('asiakasMyyntihinta');
						if (lisattavaTuoteSelect && asiakasMyyntihintaInput) {
							lisattavaTuoteSelect.addEventListener('change', function () {
								const valittuTuote = this.options[this.selectedIndex];
								asiakasMyyntihintaInput.value = valittuTuote.dataset.hinta || '';
							});
						}

						<c:if test="${avaaSopimuslomake}">
							var sopimusModalElement = document.getElementById('lisaaSopimusModal');
							if (sopimusModalElement) {
								new bootstrap.Modal(sopimusModalElement).show();
							}
						</c:if>

						const yhElement = document.getElementById('muokkaaYhModal');
						const yhModalOlio = yhElement ? new bootstrap.Modal(yhElement) : null;

						const lokiElement = document.getElementById('muokkaaLokiModal');
						const lokiModalOlio = lokiElement ? new bootstrap.Modal(lokiElement) : null;

						/* 1. Yhteyshenkilön muokkaustoiminto */
						document.querySelectorAll('.muokkaa-yh-btn').forEach(btn => {
							btn.addEventListener('click', function () {
								const id = this.getAttribute('data-id');
								const nimi = this.getAttribute('data-nimi');
								const rooli = this.getAttribute('data-rooli');
								const email = this.getAttribute('data-email');
								const puh = this.getAttribute('data-puh');

								// 🔌 KORJAUS: Varmistetaan 'const' alkuun ja luetaan attribuutti turvallisesti
								const palveluyksikkoId = this.getAttribute('data-palveluyksikko-id') || "";
								const onPaayhteyshenkilo = this.getAttribute('data-organisaation-paayhteyshenkilo') || "false";

								const form = document.getElementById('muokkaaYhForm');
								if (form) form.action = '${pageContext.request.contextPath}/yhteyshenkilo/muokkaa/' + id;

								if (document.getElementById('yhNimi')) document.getElementById('yhNimi').value = nimi;
								if (document.getElementById('yhRooli')) document.getElementById('yhRooli').value = rooli;
								if (document.getElementById('yhSahkoposti')) document.getElementById('yhSahkoposti').value = email;
								if (document.getElementById('yhPuhelin')) document.getElementById('yhPuhelin').value = puh;

								// 🔌 Asetetaan dynaaminen select-valinta kohdalleen
								const selectYksikko = document.getElementById('yhPalveluyksikko');
								if (selectYksikko) {
									selectYksikko.value = onPaayhteyshenkilo === "true"
										? "ORGANISAATION_PAAYHTEYSHENKILO"
										: palveluyksikkoId;
								}

								if (yhModalOlio) yhModalOlio.show();
							});
						});


						/* 2. Lokimerkinnän muokkaustoiminto */
						document.querySelectorAll('.muokkaa-loki-btn').forEach(btn => {
							btn.addEventListener('click', function () {
								const id = this.getAttribute('data-id');
								const teksti = this.getAttribute('data-teksti');
								const paivamaara = this.getAttribute('data-paivamaara');
								// 🔌 UUSI: Luetaan kirjaukseen liitetyn tyypin ID talteen painikkeesta
								const kirjaustyyppiId = this.getAttribute('data-kirjaustyyppi-id');

								const form = document.getElementById('muokkaaLokiForm');
								if (form) form.action = '${pageContext.request.contextPath}/kirjaus/muokkaa/' + id;

								if (document.getElementById('lokiTeksti')) document.getElementById('lokiTeksti').value = teksti;
								if (document.getElementById('lokiPaivamaara')) {
									document.getElementById('lokiPaivamaara').value = paivamaara || '';
								}

								// 🔌 UUSI: Asetetaan kirjauksen nykyinen kirjaustyyppi dynaamisesti valituksi alasvetovalikkoon
								const tyyppiSelect = document.getElementById('lokiKirjaustyyppiId');
								if (tyyppiSelect) {
									tyyppiSelect.value = kirjaustyyppiId || "";
								}

								// 🔗 Nollataan valikko aina tyhjäksi – roolina vain uuden linkin lisääminen!
								const selectElement = document.getElementById('lokiLinkitettavaId');
								if (selectElement) {
									selectElement.value = "";
								}

								if (lokiModalOlio) lokiModalOlio.show();
							});
						});

						/* Tehtävän muokkaustoiminto */
						const tehtavaElement = document.getElementById('muokkaaTehtavaModal');
						const tehtavaModalOlio = tehtavaElement ? new bootstrap.Modal(tehtavaElement) : null;
						document.querySelectorAll('.muokkaa-tehtava-btn').forEach(btn => {
							btn.addEventListener('click', function () {
								const id = this.getAttribute('data-id');
								const otsikko = this.getAttribute('data-otsikko');
								const kuvaus = this.getAttribute('data-kuvaus');
								const luonti = this.getAttribute('data-luonti');
								const maarapaiva = this.getAttribute('data-maarapaiva');

								const form = document.getElementById('muokkaaTehtavaForm');
								if (form) form.action = '${pageContext.request.contextPath}/tehtava/' + id + '/muokkaa';
								if (document.getElementById('muokkaaTehtavaOtsikko')) {
									document.getElementById('muokkaaTehtavaOtsikko').value = otsikko || '';
								}
								if (document.getElementById('muokkaaTehtavaKuvaus')) {
									document.getElementById('muokkaaTehtavaKuvaus').value = kuvaus || '';
								}
								if (document.getElementById('muokkaaTehtavaLuonti')) {
									document.getElementById('muokkaaTehtavaLuonti').value = luonti || '';
								}
								if (document.getElementById('muokkaaTehtavaMaarapaiva')) {
									document.getElementById('muokkaaTehtavaMaarapaiva').value = maarapaiva || '';
								}
								if (tehtavaModalOlio) tehtavaModalOlio.show();
							});
						});



						/* 3. Myydyn palvelun muokkaustoiminto */
						document.querySelectorAll('.muokkaa-palvelu-painike').forEach(button => {
							button.addEventListener('click', function () {
								const id = this.getAttribute('data-id');
								const tuoteNimi = this.getAttribute('data-tuote');
								const maara = this.getAttribute('data-maara');
								const hinta = this.getAttribute('data-hinta');
								const pvm = this.getAttribute('data-pvm');

								const form = document.getElementById('muokkaaPalveluForm');
								if (form) form.action = '${pageContext.request.contextPath}/palvelu/muokkaa/' + id;

								if (document.getElementById('muokkaaOtsikko')) document.getElementById('muokkaaOtsikko').innerText = "Muokkaa riviä: " + tuoteNimi;
								if (document.getElementById('muokkaaTuoteNimi')) document.getElementById('muokkaaTuoteNimi').value = tuoteNimi;
								if (document.getElementById('muokkaaMaara')) document.getElementById('muokkaaMaara').value = maara;
								if (document.getElementById('muokkaaHinta')) document.getElementById('muokkaaHinta').value = hinta;
								if (document.getElementById('muokkaaPvm')) document.getElementById('muokkaaPvm').value = pvm;
							});
						});

						/* 4. Myydyn palvelun poistotoiminto */
						document.querySelectorAll('.avaapoistomodal').forEach(button => {
							button.addEventListener('click', function () {
								const id = this.getAttribute('data-id');
								const tuoteNimi = this.getAttribute('data-tuote');

								if (document.getElementById('poistettavaTuoteNimi')) {
									document.getElementById('poistettavaTuoteNimi').innerText = tuoteNimi;
								}

								const poistaForm = document.getElementById('poistaPalveluForm');
								if (poistaForm) {
									poistaForm.action = '${pageContext.request.contextPath}/palvelu/poista/' + id;
								}
							});
						});

						/* 5. Palveluyksikön muokkaustoiminto */
						document.querySelectorAll('.muokkaa-py-btn').forEach(btn => {
							btn.addEventListener('click', function () {
								const id = this.getAttribute('data-id');
								const nimi = this.getAttribute('data-nimi');
								const alue = this.getAttribute('data-alue');
								const katu = this.getAttribute('data-katu');
								const pno = this.getAttribute('data-pno');
								const ptp = this.getAttribute('data-ptp');
								const puh = this.getAttribute('data-puh');
								const email = this.getAttribute('data-email');
								const kuvaus = this.getAttribute('data-kuvaus');

								const form = document.getElementById('muokkaaPyForm');
								if (form) form.action = '${pageContext.request.contextPath}/palveluyksikko/muokkaa/' + id;

								if (document.getElementById('pyNimi')) document.getElementById('pyNimi').value = nimi;
								if (document.getElementById('pyHyvinvointialue')) document.getElementById('pyHyvinvointialue').value = alue;
								if (document.getElementById('pyKatuosoite')) document.getElementById('pyKatuosoite').value = katu;
								if (document.getElementById('pyPostinumero')) document.getElementById('pyPostinumero').value = pno;
								if (document.getElementById('pyPostitoimipaikka')) document.getElementById('pyPostitoimipaikka').value = ptp;
								if (document.getElementById('pyPuhelin')) document.getElementById('pyPuhelin').value = puh;
								if (document.getElementById('pySahkoposti')) document.getElementById('pySahkoposti').value = email;
								if (document.getElementById('pyKuvaus')) document.getElementById('pyKuvaus').value = kuvaus;

								const modalElement = document.getElementById('muokkaaPyModal');
								if (modalElement) {
									const uusiModal = new bootstrap.Modal(modalElement);
									uusiModal.show();
								}
							});
						});
					</script>
				</body>

				</html>