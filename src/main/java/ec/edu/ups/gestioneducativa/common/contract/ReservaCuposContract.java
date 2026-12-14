package ec.edu.ups.gestioneducativa.common.contract;
/** Owner: Pedro. Consumer: matricula. Must run inside caller transaction and execute conditional cupo decrement; return false when no row was reserved. RF-18..20, DA-03. */
public interface ReservaCuposContract { boolean reservarCupo(Integer idGrupo); }
