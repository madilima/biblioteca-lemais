import { Pipe, PipeTransform } from '@angular/core';

const ROTULOS: Record<string, string> = {
  COMUM: 'Comum',
  DIDATICO: 'Didático',
  RARO: 'Raro',
  DISPONIVEL: 'Disponível',
  EMPRESTADO: 'Emprestado',
  INATIVO: 'Inativo',
  EM_ABERTO: 'Em aberto',
  CONCLUIDO: 'Concluído',
  EM_DIA: 'Em dia',
  EM_ATRASO: 'Em atraso',
  PENDENTE: 'Pendente',
  PAGA: 'Paga',
};

/** Traduz os valores dos enums da API para texto de tela: {{ 'EM_ATRASO' | rotulo }} -> "Em atraso". */
@Pipe({ name: 'rotulo' })
export class RotuloPipe implements PipeTransform {
  transform(valor: string): string {
    return ROTULOS[valor] ?? valor;
  }
}
