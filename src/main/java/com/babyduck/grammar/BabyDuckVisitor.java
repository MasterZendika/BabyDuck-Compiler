// Generated from com/babyduck/grammar/BabyDuck.g4 by ANTLR 4.13.1
package com.babyduck.grammar;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link BabyDuckParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface BabyDuckVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#programa}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrograma(BabyDuckParser.ProgramaContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#mainBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMainBlock(BabyDuckParser.MainBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#vars}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVars(BabyDuckParser.VarsContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#declVar}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclVar(BabyDuckParser.DeclVarContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(BabyDuckParser.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#funcs}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuncs(BabyDuckParser.FuncsContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#funcion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuncion(BabyDuckParser.FuncionContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#parametros}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParametros(BabyDuckParser.ParametrosContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#statementList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatementList(BabyDuckParser.StatementListContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#statement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatement(BabyDuckParser.StatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#assign}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssign(BabyDuckParser.AssignContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#print}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrint(BabyDuckParser.PrintContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#printArg}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrintArg(BabyDuckParser.PrintArgContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#cycle}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCycle(BabyDuckParser.CycleContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#condition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCondition(BabyDuckParser.ConditionContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlock(BabyDuckParser.BlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#fCallStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFCallStmt(BabyDuckParser.FCallStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#argumentos}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgumentos(BabyDuckParser.ArgumentosContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#fCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFCall(BabyDuckParser.FCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#returnStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnStmt(BabyDuckParser.ReturnStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpresion(BabyDuckParser.ExpresionContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#opRelacional}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOpRelacional(BabyDuckParser.OpRelacionalContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#exp}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExp(BabyDuckParser.ExpContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#opAditivo}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOpAditivo(BabyDuckParser.OpAditivoContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#termino}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTermino(BabyDuckParser.TerminoContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#opMultiplicativo}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOpMultiplicativo(BabyDuckParser.OpMultiplicativoContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#factor}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFactor(BabyDuckParser.FactorContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#signoOpcional}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSignoOpcional(BabyDuckParser.SignoOpcionalContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#varCte}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVarCte(BabyDuckParser.VarCteContext ctx);
	/**
	 * Visit a parse tree produced by {@link BabyDuckParser#cte}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCte(BabyDuckParser.CteContext ctx);
}