extern "C" {
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
}

struct Node {
  int data;
  struct Node *next;
  struct Node *prev;
};

struct Node *head;

struct Node *get(int data) {
  struct Node *n = (struct Node *)malloc(sizeof(struct Node));
  n->data = data;
  n->prev = NULL;
  n->next = NULL;
  return n;
}

void hInsert(int data) {
  struct Node *n = get(data);
  if (head == NULL) {
    head = n;
    return;
  }
  head->prev = n;
  n->next = head;
  head = n;
}

void insert(int data) {
  struct Node *temp = head;
  struct Node *n = get(data);
  if (head == NULL) {
    head = n;
    return;
  }
  while (temp->next != NULL) {
    temp = temp->next;
  }
  temp->next = n;
  n->prev = temp;
}

char *toString() {
  char *str = NULL;
  str = malloc(1);
  str[0] = '\0';

  size_t size = 0;
  struct Node *t = head;

  char buffer[32];
  snprintf(buffer, sizeof(buffer), "%d", t->data);

  while (t != NULL) {
    size_t nl = size + strlen(buffer) + 1; // new length
    char *temp = realloc(str, nl);         // buffer

    if (temp == NULL) {
      free(str);
      return NULL;
    } else {
      str = temp;
      strcat(str, buffer);
      size += strlen(buffer);
    }

    t = t->next;
  }
  return str;
}

int main() {
  head = NULL;
  hInsert(1);
  char *s = toString();
  printf("%s\n", s);
  free(s);
}