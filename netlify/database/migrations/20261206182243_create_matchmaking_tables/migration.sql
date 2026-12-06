CREATE SEQUENCE "public"."match_code_seq" INCREMENT BY 1 MINVALUE 100001 MAXVALUE 199999 START WITH 100001 CACHE 1 CYCLE;--> statement-breakpoint
CREATE SEQUENCE "public"."private_code_seq" INCREMENT BY 1 MINVALUE 200001 MAXVALUE 999999 START WITH 200001 CACHE 1 CYCLE;--> statement-breakpoint
CREATE TABLE "waiting_rooms" (
	"room_code" text PRIMARY KEY,
	"game_type" text NOT NULL,
	"max_players" integer NOT NULL,
	"host_name" text NOT NULL,
	"players" text[] DEFAULT '{}'::text[] NOT NULL,
	"created_at" timestamp with time zone DEFAULT now() NOT NULL,
	"updated_at" timestamp with time zone DEFAULT now() NOT NULL
);
--> statement-breakpoint
CREATE INDEX "waiting_rooms_game_type_idx" ON "waiting_rooms" ("game_type","created_at");