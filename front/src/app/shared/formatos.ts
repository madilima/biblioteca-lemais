// Formatação para usar dentro de textos no TypeScript (ex.: mensagens de sucesso).
// Nos templates, prefira os pipes "currency" e "date".

/** 2.5 -> "R$ 2,50" */
export function emReais(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

/** "2026-11-15" -> "15/11/2026" (sem passar por fuso horário). */
export function emData(dataIso: string): string {
  const [ano, mes, dia] = dataIso.split('-');
  return `${dia}/${mes}/${ano}`;
}
