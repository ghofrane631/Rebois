import { Pipe, PipeTransform } from '@angular/core';

/** Les conteneurs Docker donnent l'heure universelle (UTC) sans le préciser : on affiche l'heure locale. */
@Pipe({ name: 'heure' })
export class HeurePipe implements PipeTransform {
  transform(date?: string | null): string {
    if (!date) { return '—'; }
    const utc = /Z$|[+-]\d\d:\d\d$/.test(date) ? date : date + 'Z';
    return new Date(utc).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
  }
}
