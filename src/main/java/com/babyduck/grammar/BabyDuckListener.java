// Generated from com/babyduck/grammar/BabyDuck.g4 by ANTLR 4.13.1
package com.babyduck.grammar;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link BabyDuckParser}.
 */
public interface BabyDuckListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#programa}.
	 * @param ctx the parse tree
	 */
	void enterPrograma(BabyDuckParser.ProgramaContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#programa}.
	 * @param ctx the parse tree
	 */
	void exitPrograma(BabyDuckParser.ProgramaContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#mainBlock}.
	 * @param ctx the parse tree
	 */
	void enterMainBlock(BabyDuckParser.MainBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#mainBlock}.
	 * @param ctx the parse tree
	 */
	void exitMainBlock(BabyDuckParser.MainBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#vars}.
	 * @param ctx the parse tree
	 */
	void enterVars(BabyDuckParser.VarsContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#vars}.
	 * @param ctx the parse tree
	 */
	void exitVars(BabyDuckParser.VarsContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#declVar}.
	 * @param ctx the parse tree
	 */
	void enterDeclVar(BabyDuckParser.DeclVarContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#declVar}.
	 * @param ctx the parse tree
	 */
	void exitDeclVar(BabyDuckParser.DeclVarContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#type}.
	 * @param ctx the parse tree
	 */
	void enterType(BabyDuckParser.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#type}.
	 * @param ctx the parse tree
	 */
	void exitType(BabyDuckParser.TypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#funcs}.
	 * @param ctx the parse tree
	 */
	void enterFuncs(BabyDuckParser.FuncsContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#funcs}.
	 * @param ctx the parse tree
	 */
	void exitFuncs(BabyDuckParser.FuncsContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#funcion}.
	 * @param ctx the parse tree
	 */
	void enterFuncion(BabyDuckParser.FuncionContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#funcion}.
	 * @param ctx the parse tree
	 */
	void exitFuncion(BabyDuckParser.FuncionContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#parametros}.
	 * @param ctx the parse tree
	 */
	void enterParametros(BabyDuckParser.ParametrosContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#parametros}.
	 * @param ctx the parse tree
	 */
	void exitParametros(BabyDuckParser.ParametrosContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#statementList}.
	 * @param ctx the parse tree
	 */
	void enterStatementList(BabyDuckParser.StatementListContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#statementList}.
	 * @param ctx the parse tree
	 */
	void exitStatementList(BabyDuckParser.StatementListContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterStatement(BabyDuckParser.StatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitStatement(BabyDuckParser.StatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#assign}.
	 * @param ctx the parse tree
	 */
	void enterAssign(BabyDuckParser.AssignContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#assign}.
	 * @param ctx the parse tree
	 */
	void exitAssign(BabyDuckParser.AssignContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#print}.
	 * @param ctx the parse tree
	 */
	void enterPrint(BabyDuckParser.PrintContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#print}.
	 * @param ctx the parse tree
	 */
	void exitPrint(BabyDuckParser.PrintContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#printArg}.
	 * @param ctx the parse tree
	 */
	void enterPrintArg(BabyDuckParser.PrintArgContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#printArg}.
	 * @param ctx the parse tree
	 */
	void exitPrintArg(BabyDuckParser.PrintArgContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#cycle}.
	 * @param ctx the parse tree
	 */
	void enterCycle(BabyDuckParser.CycleContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#cycle}.
	 * @param ctx the parse tree
	 */
	void exitCycle(BabyDuckParser.CycleContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#condition}.
	 * @param ctx the parse tree
	 */
	void enterCondition(BabyDuckParser.ConditionContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#condition}.
	 * @param ctx the parse tree
	 */
	void exitCondition(BabyDuckParser.ConditionContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#block}.
	 * @param ctx the parse tree
	 */
	void enterBlock(BabyDuckParser.BlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#block}.
	 * @param ctx the parse tree
	 */
	void exitBlock(BabyDuckParser.BlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#fCallStmt}.
	 * @param ctx the parse tree
	 */
	void enterFCallStmt(BabyDuckParser.FCallStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#fCallStmt}.
	 * @param ctx the parse tree
	 */
	void exitFCallStmt(BabyDuckParser.FCallStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#argumentos}.
	 * @param ctx the parse tree
	 */
	void enterArgumentos(BabyDuckParser.ArgumentosContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#argumentos}.
	 * @param ctx the parse tree
	 */
	void exitArgumentos(BabyDuckParser.ArgumentosContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#fCall}.
	 * @param ctx the parse tree
	 */
	void enterFCall(BabyDuckParser.FCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#fCall}.
	 * @param ctx the parse tree
	 */
	void exitFCall(BabyDuckParser.FCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#returnStmt}.
	 * @param ctx the parse tree
	 */
	void enterReturnStmt(BabyDuckParser.ReturnStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#returnStmt}.
	 * @param ctx the parse tree
	 */
	void exitReturnStmt(BabyDuckParser.ReturnStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterExpresion(BabyDuckParser.ExpresionContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitExpresion(BabyDuckParser.ExpresionContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#opRelacional}.
	 * @param ctx the parse tree
	 */
	void enterOpRelacional(BabyDuckParser.OpRelacionalContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#opRelacional}.
	 * @param ctx the parse tree
	 */
	void exitOpRelacional(BabyDuckParser.OpRelacionalContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#exp}.
	 * @param ctx the parse tree
	 */
	void enterExp(BabyDuckParser.ExpContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#exp}.
	 * @param ctx the parse tree
	 */
	void exitExp(BabyDuckParser.ExpContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#opAditivo}.
	 * @param ctx the parse tree
	 */
	void enterOpAditivo(BabyDuckParser.OpAditivoContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#opAditivo}.
	 * @param ctx the parse tree
	 */
	void exitOpAditivo(BabyDuckParser.OpAditivoContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#termino}.
	 * @param ctx the parse tree
	 */
	void enterTermino(BabyDuckParser.TerminoContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#termino}.
	 * @param ctx the parse tree
	 */
	void exitTermino(BabyDuckParser.TerminoContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#opMultiplicativo}.
	 * @param ctx the parse tree
	 */
	void enterOpMultiplicativo(BabyDuckParser.OpMultiplicativoContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#opMultiplicativo}.
	 * @param ctx the parse tree
	 */
	void exitOpMultiplicativo(BabyDuckParser.OpMultiplicativoContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#factor}.
	 * @param ctx the parse tree
	 */
	void enterFactor(BabyDuckParser.FactorContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#factor}.
	 * @param ctx the parse tree
	 */
	void exitFactor(BabyDuckParser.FactorContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#signoOpcional}.
	 * @param ctx the parse tree
	 */
	void enterSignoOpcional(BabyDuckParser.SignoOpcionalContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#signoOpcional}.
	 * @param ctx the parse tree
	 */
	void exitSignoOpcional(BabyDuckParser.SignoOpcionalContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#varCte}.
	 * @param ctx the parse tree
	 */
	void enterVarCte(BabyDuckParser.VarCteContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#varCte}.
	 * @param ctx the parse tree
	 */
	void exitVarCte(BabyDuckParser.VarCteContext ctx);
	/**
	 * Enter a parse tree produced by {@link BabyDuckParser#cte}.
	 * @param ctx the parse tree
	 */
	void enterCte(BabyDuckParser.CteContext ctx);
	/**
	 * Exit a parse tree produced by {@link BabyDuckParser#cte}.
	 * @param ctx the parse tree
	 */
	void exitCte(BabyDuckParser.CteContext ctx);
}